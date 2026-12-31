import com.thoughtworks.gauge.SkipScenarioException;
import com.thoughtworks.gauge.Step;

/**
 * Các step tiện ích dùng chung.
 */
public class CommonStep {

    @Step("gán giá trị <value> vào biến <variable>")
    public void assign(String value, String variable) {
        Store.set(variable, Store.resolve(value));
    }

    /** Đổi ngày viết theo giao diện (dd/MM/yyyy) hoặc dạng API (yyyy-MM-dd) về dạng API yyyy-MM-dd. */
    @Step("gán ngày <date> theo định dạng API vào biến <variable>")
    public void assignApiDate(String date, String variable) {
        String text = Store.resolve(date).trim();
        java.time.LocalDate value = text.contains("/")
                ? java.time.LocalDate.parse(text, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : java.time.LocalDate.parse(text);
        Store.set(variable, value.toString());
    }

    @Step("chờ <seconds> giây")
    public void waitSeconds(int seconds) throws InterruptedException {
        Thread.sleep(seconds * 1000L);
    }

    /** Đánh dấu scenario chưa tự động hoá được, report sẽ hiện trạng thái Skipped kèm lý do. */
    @Step("kiểm thử thủ công: <reason>")
    public void manual(String reason) {
        throw new SkipScenarioException("Kiểm thử thủ công: " + reason);
    }
}
