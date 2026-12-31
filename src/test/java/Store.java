import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import com.thoughtworks.gauge.datastore.SpecDataStore;
import com.thoughtworks.gauge.datastore.SuiteDataStore;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lưu và đọc biến dùng trong spec/concept.
 *
 * Quy ước tên biến:
 *   :SC_xxx  -> sống trong 1 scenario
 *   :SP_xxx  -> sống trong 1 spec
 *   :ST_xxx  -> sống trong cả lần chạy (suite)
 *
 * Biến ngày động:
 *   :now_[+3+0+0]_[yyyy-MM-dd]  -> hôm nay +3 ngày, +0 tháng, +0 năm, format yyyy-MM-dd
 *   :now_[yyyy-MM-dd]           -> hôm nay
 *
 * Chuỗi chữ ngẫu nhiên (dùng làm tên khách duy nhất cho mỗi lần chạy):
 *   :random_[8]                 -> 8 chữ cái, viết hoa chữ đầu, vd "Qwhxkzpa"
 *   :space_[3]                  -> 3 khoảng trắng
 *
 * Giá trị từ file cấu hình (env/default/*.properties):
 *   :ENV_admin_username         -> giá trị admin_username trong admin.properties (ô bảng Gauge tự cắt khoảng trắng nên cần cách viết này)
 *
 * Chèn biến vào giữa chuỗi:
 *   "$.bookings[?(@.lastname=='${:SC_ho}')]"  -> thay ${:SC_ho} bằng giá trị đã lưu
 */
public final class Store {

    private static final Pattern NOW = Pattern.compile(
            ":now_(?:\\[([+-]?\\d+)([+-]\\d+)([+-]\\d+)\\]_)?\\[(.+)\\]");
    private static final Pattern RANDOM = Pattern.compile(":random_\\[(\\d+)\\]");
    private static final Pattern SPACE = Pattern.compile(":space_\\[(\\d+)\\]");
    private static final Pattern INLINE = Pattern.compile("\\$\\{(:S[CPT]_[^}]+)\\}");
    private static final Random RND = new Random();

    private Store() {
    }

    public static void set(String variable, Object value) {
        String name = variable.trim();
        if (name.startsWith(":SP_")) {
            SpecDataStore.put(name, value);
        } else if (name.startsWith(":ST_")) {
            SuiteDataStore.put(name, value);
        } else {
            ScenarioDataStore.put(name, value);
        }
    }

    public static Object get(String variable) {
        String name = variable.trim();
        if (name.startsWith(":SP_")) {
            return SpecDataStore.get(name);
        }
        if (name.startsWith(":ST_")) {
            return SuiteDataStore.get(name);
        }
        return ScenarioDataStore.get(name);
    }

    /**
     * Đổi giá trị viết trong spec thành giá trị thật:
     * biến (:SC_/:SP_/:ST_) -> giá trị đã lưu, :now_... -> ngày, còn lại giữ nguyên.
     */
    public static String resolve(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();

        Matcher m = NOW.matcher(value);
        if (m.matches()) {
            LocalDate date = LocalDate.now();
            if (m.group(1) != null) {
                date = date.plusDays(Long.parseLong(m.group(1)))
                        .plusMonths(Long.parseLong(m.group(2)))
                        .plusYears(Long.parseLong(m.group(3)));
            }
            return date.format(DateTimeFormatter.ofPattern(m.group(4)));
        }

        if (value.startsWith(":ENV_")) {
            // Đọc từ file cấu hình env/default/*.properties, vd :ENV_admin_username -> admin_username
            String key = value.substring(":ENV_".length());
            String env = System.getenv(key);
            if (env == null || env.isBlank()) {
                throw new IllegalStateException("Thiếu cấu hình '" + key + "'. Tạo env/default/admin.properties theo mẫu admin.properties.example");
            }
            return env.trim();
        }

        Matcher r = RANDOM.matcher(value);
        if (r.matches()) {
            return randomLetters(Integer.parseInt(r.group(1)));
        }

        Matcher sp = SPACE.matcher(value);
        if (sp.matches()) {
            return " ".repeat(Integer.parseInt(sp.group(1)));
        }

        if (isVariable(value)) {
            Object stored = get(value);
            if (stored == null) {
                throw new IllegalStateException("Biến " + value + " chưa được gán giá trị");
            }
            return String.valueOf(stored);
        }

        Matcher inline = INLINE.matcher(raw);
        if (inline.find()) {
            return inline.replaceAll(mr -> Matcher.quoteReplacement(resolve(mr.group(1))));
        }
        return raw;
    }

    /** Giống resolve() nhưng trả về null nếu biến chưa được gán (dùng cho bước dọn dẹp). */
    public static String resolveOrNull(String raw) {
        if (raw != null && isVariable(raw.trim()) && get(raw.trim()) == null) {
            return null;
        }
        return resolve(raw);
    }

    private static boolean isVariable(String value) {
        return value.startsWith(":SC_") || value.startsWith(":SP_") || value.startsWith(":ST_");
    }

    private static String randomLetters(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            char c = (char) ('a' + RND.nextInt(26));
            sb.append(i == 0 ? Character.toUpperCase(c) : c);
        }
        return sb.toString();
    }
}
