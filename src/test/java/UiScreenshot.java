import com.thoughtworks.gauge.screenshot.CustomScreenshotWriter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Gauge tự gọi khi step fail (screenshot_on_failure = true): chụp nội dung trình duyệt và đính vào report.
 * Scenario API (không mở trình duyệt) sẽ không có ảnh.
 */
public class UiScreenshot implements CustomScreenshotWriter {

    @Override
    public String takeScreenshot() {
        if (UiStep.driver() == null) {
            return "";
        }
        try {
            byte[] png = ((TakesScreenshot) UiStep.driver()).getScreenshotAs(OutputType.BYTES);
            Path dir = Path.of(System.getenv("gauge_screenshots_dir"));
            Files.createDirectories(dir);
            String name = "screenshot-" + UUID.randomUUID() + ".png";
            Files.write(dir.resolve(name), png);
            return name;
        } catch (Exception e) {
            return "";
        }
    }
}
