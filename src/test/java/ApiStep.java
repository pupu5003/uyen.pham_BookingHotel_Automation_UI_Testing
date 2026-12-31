import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.jayway.jsonpath.JsonPath;
import com.thoughtworks.gauge.Gauge;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Các step dùng chung để gọi và kiểm tra API.
 * Mọi giá trị trong bảng/tham số đều đi qua Store.resolve() nên dùng được biến (:SC_xxx) và ngày động (:now_...).
 */
public class ApiStep {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private Duration timeout = Duration.ofSeconds(30);
    private final Map<String, String> headers = new LinkedHashMap<>();
    private String body;
    private HttpResponse<String> response;

    // ---------- Chuẩn bị request ----------

    @Step("khởi tạo request với timeout bằng <seconds> giây")
    public void initRequest(int seconds) {
        timeout = Duration.ofSeconds(seconds);
        headers.clear();
        body = null;
        response = null;
    }

    @Step("với headers <table>")
    public void withHeaders(Table table) {
        for (TableRow row : TableUtil.rows(table)) {
            headers.put(row.getCell("key").trim(), Store.resolve(row.getCell("value")));
        }
    }

    @Step("với json body <table>")
    public void withJsonBody(Table table) {
        JsonObject json = new JsonObject();
        for (TableRow row : TableUtil.rows(table)) {
            setByPath(json, row.getCell("path"), toJson(row.getCell("type"), Store.resolve(row.getCell("value"))));
        }
        body = json.toString();
    }

    @Step("với body từ file <filePath>")
    public void withBodyFromFile(String filePath) throws IOException {
        String root = System.getenv("GAUGE_PROJECT_ROOT");
        Path path = root == null ? Path.of(filePath) : Path.of(root, filePath);
        body = Files.readString(path);
    }

    @Step("với body từ biến <variable>")
    public void withBodyFromVariable(String variable) {
        body = Store.resolve(variable);
    }

    // ---------- Gửi request ----------

    @Step("gửi request <method> đến <url>")
    public void sendRequest(String method, String url) throws IOException, InterruptedException {
        String realUrl = Store.resolve(url);
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(realUrl))
                .timeout(timeout)
                .method(method.trim().toUpperCase(), publisher);
        headers.forEach(builder::header);

        Gauge.writeMessage(String.format("Request: %s %s%nHeaders: %s%nBody: %s", method, realUrl, headers, body));
        response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        Gauge.writeMessage(String.format("Response: %d%nBody: %s", response.statusCode(), response.body()));
    }

    // ---------- Kiểm tra response ----------

    @Step("kiểm tra status bằng <status>")
    public void verifyStatus(int status) {
        assertThat(response.statusCode())
                .as("Status code. Body: %s", response.body())
                .isEqualTo(status);
    }

    @Step("kiểm tra body response thoả các điều kiện trong bảng <table>")
    public void verifyBody(Table table) {
        for (TableRow row : TableUtil.rows(table)) {
            String path = Store.resolve(row.getCell("path")).trim();
            String type = row.getCell("type").trim().toLowerCase();
            String expected = Store.resolve(row.getCell("expression")).trim();
            Object actual = readBody(path);

            switch (type) {
                case "number" -> assertThat(new BigDecimal(String.valueOf(actual)))
                        .as(path).isEqualByComparingTo(new BigDecimal(expected));
                case "bool", "boolean" -> assertThat(String.valueOf(actual))
                        .as(path).isEqualToIgnoringCase(expected);
                case "null" -> assertThat(actual).as(path).isNull();
                default -> assertThat(String.valueOf(actual)).as(path).isEqualTo(expected);
            }
        }
    }

    // ---------- Lưu giá trị vào biến ----------

    @Step("lưu giá trị header <name> vào <variable>")
    public void saveHeader(String name, String variable) {
        String value = response.headers().firstValue(name)
                .orElseThrow(() -> new AssertionError("Response không có header " + name));
        Store.set(variable, value);
    }

    @Step("kiểm tra số phần tử thoả <jsonPath> bằng <count>")
    public void verifyCount(String jsonPath, int count) {
        Object actual = readBody(Store.resolve(jsonPath));
        int size = actual instanceof List<?> list ? list.size() : (actual == null ? 0 : 1);
        assertThat(size).as("Số phần tử thoả %s", Store.resolve(jsonPath)).isEqualTo(count);
    }

    /** Lấy phần tử đầu tiên của kết quả lọc (vd phòng đầu tiên cùng loại trong danh sách phòng). */
    @Step("lưu phần tử đầu tiên body <jsonPath> vào <variable>")
    public void saveFirstBodyValue(String jsonPath, String variable) {
        Object value = readBody(Store.resolve(jsonPath));
        if (value instanceof List<?> list) {
            assertThat(list).as("Kết quả của %s", Store.resolve(jsonPath)).isNotEmpty();
            value = list.get(0);
        }
        Store.set(variable, String.valueOf(value));
    }

    @Step("lưu giá trị body <jsonPath> vào <variable>")
    public void saveBodyValue(String jsonPath, String variable) {
        Object value = readBody(Store.resolve(jsonPath));
        // Biểu thức lọc [?(...)] luôn trả về danh sách: lấy phần tử duy nhất nếu có
        if (value instanceof List<?> list) {
            assertThat(list).as("Kết quả của %s", jsonPath).hasSize(1);
            value = list.get(0);
        }
        Store.set(variable, String.valueOf(value));
    }

    @Step("nối chuỗi văn bản <first> <second> <third> và lưu vào biến <variable>")
    public void concat(String first, String second, String third, String variable) {
        Store.set(variable, Store.resolve(first) + Store.resolve(second) + Store.resolve(third));
    }

    // ---------- Hàm hỗ trợ ----------

    private Object readBody(String jsonPath) {
        assertThat(response.body()).as("Response body rỗng").isNotBlank();
        return JsonPath.read(response.body(), jsonPath.trim());
    }

    /** Chuyển giá trị chữ trong bảng thành kiểu JSON theo cột type. */
    private static JsonElement toJson(String type, String value) {
        return switch (type.trim().toLowerCase()) {
            case "number" -> new JsonPrimitive(new BigDecimal(value.trim()));
            case "bool", "boolean" -> new JsonPrimitive(Boolean.parseBoolean(value.trim()));
            case "null" -> JsonNull.INSTANCE;
            case "json", "object", "array" -> JsonParser.parseString(value);
            default -> new JsonPrimitive(value);
        };
    }

    /** Gán giá trị theo đường dẫn dạng $.a.b.c, tự tạo object lồng nhau. */
    private static void setByPath(JsonObject root, String path, JsonElement value) {
        String[] keys = path.trim().replaceFirst("^\\$\\.", "").split("\\.");
        JsonObject current = root;
        for (int i = 0; i < keys.length - 1; i++) {
            if (!current.has(keys[i]) || !current.get(keys[i]).isJsonObject()) {
                current.add(keys[i], new JsonObject());
            }
            current = current.getAsJsonObject(keys[i]);
        }
        current.add(keys[keys.length - 1], value);
    }
}
