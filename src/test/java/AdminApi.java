import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Gọi các API cần quyền admin, dùng cho bước chuẩn bị và dọn dẹp dữ liệu test.
 */
final class AdminApi {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30)).build();

    private AdminApi() {
    }

    static String login() throws IOException, InterruptedException {
        String body = "{\"username\":\"" + Store.resolve(":ENV_admin_username")
                + "\",\"password\":\"" + Store.resolve(":ENV_admin_password") + "\"}";
        HttpResponse<String> res = send(request("/auth/login")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)));
        return res.headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(
                System.getenv().getOrDefault("base_url", "https://automationintesting.online") + "/api" + path));
    }

    static HttpResponse<String> send(HttpRequest.Builder builder) throws IOException, InterruptedException {
        return CLIENT.send(builder.timeout(Duration.ofSeconds(30)).build(), HttpResponse.BodyHandlers.ofString());
    }
}
