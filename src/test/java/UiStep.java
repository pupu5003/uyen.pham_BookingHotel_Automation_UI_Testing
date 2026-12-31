import com.thoughtworks.gauge.AfterScenario;
import com.thoughtworks.gauge.BeforeScenario;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;
import com.thoughtworks.gauge.TableRow;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumNetworkConditions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Các step thao tác giao diện đặt phòng (Selenium).
 * Trình duyệt chỉ được mở cho scenario có tag "ui".
 */
public class UiStep {

    // ---------- Locator ----------
    private static final By BOOKING_CARD = By.xpath("//h2[normalize-space()='Book This Room']");
    private static final By RESERVE_BUTTON = By.xpath("//button[normalize-space()='Reserve Now']");
    private static final By CANCEL_BUTTON = By.xpath("//button[normalize-space()='Cancel']");
    private static final By PRICE_SUMMARY = By.xpath("//h3[normalize-space()='Price Summary']/..");
    private static final By CONFIRMATION = By.xpath("//*[normalize-space()='Booking Confirmed']");
    private static final By ERROR_ALERT = By.cssSelector(".alert-danger");
    private static final By AVAILABILITY_BUTTON = By.xpath("//button[contains(normalize-space(),'Check Availability')]");
    private static final By BOOK_NOW_LINKS = By.xpath("//a[contains(@href,'/reservation/')]");

    /** Tên ô nhập trong test design -> thuộc tính name trên form. */
    private static final Map<String, String> FIELDS = Map.of(
            "tên", "firstname", "firstname", "firstname",
            "họ", "lastname", "lastname", "lastname",
            "email", "email",
            "số điện thoại", "phone", "phone", "phone");

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Keys MODIFIER = System.getProperty("os.name").toLowerCase().contains("mac")
            ? Keys.COMMAND : Keys.CONTROL;

    private static WebDriver driver;

    // ---------- Mở / đóng trình duyệt ----------

    @BeforeScenario(tags = "ui")
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getenv().getOrDefault("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900", "--disable-notifications");
        driver = new ChromeDriver(options);
    }

    @AfterScenario(tags = "ui")
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    static WebDriver driver() {
        return driver;
    }

    // ---------- Trang chủ: chọn ngày ----------

    @Step("mở trang chủ")
    public void openHome() {
        driver.get(baseUrl() + "/");
        waitVisible(AVAILABILITY_BUTTON);
    }

    @Step("chọn ngày nhận phòng <date>")
    public void chooseCheckin(String date) {
        typeDate("Check In", date);
    }

    @Step("chọn ngày trả phòng <date>")
    public void chooseCheckout(String date) {
        typeDate("Check Out", date);
    }

    @Step("bấm Check Availability")
    public void checkAvailability() {
        jsClick(waitVisible(AVAILABILITY_BUTTON));
        waitRoomListMatchesSelectedDates();
    }

    /**
     * Sau khi bấm Check Availability, danh sách phòng được tải lại. Chờ tới khi mọi link "Book now"
     * mang đúng ngày đang chọn ở ô Check In / Check Out (thay cho việc chờ cứng một số giây).
     */
    private void waitRoomListMatchesSelectedDates() {
        String checkin = LocalDate.parse(dateInput("Check In").getAttribute("value"), UI_DATE).format(ISO);
        String checkout = LocalDate.parse(dateInput("Check Out").getAttribute("value"), UI_DATE).format(ISO);
        String expected = "checkin=" + checkin + "&checkout=" + checkout;
        wait(15).withMessage("Danh sách phòng chưa cập nhật theo ngày " + expected).until(d -> {
            List<WebElement> links = d.findElements(BOOK_NOW_LINKS);
            return !links.isEmpty() && links.stream().allMatch(a -> String.valueOf(a.getAttribute("href")).contains(expected));
        });
    }

    private WebElement dateInput(String label) {
        return driver.findElement(By.xpath("//label[normalize-space()='" + label + "']/..//input"));
    }

    @Step("bấm Book now của phòng còn trống đầu tiên và lưu mã phòng vào biến <variable>")
    public void bookFirstAvailableRoom(String variable) {
        List<WebElement> links = wait(10).until(d -> {
            List<WebElement> found = d.findElements(BOOK_NOW_LINKS);
            return found.isEmpty() ? null : found;
        });
        String href = links.get(0).getAttribute("href");
        Matcher m = Pattern.compile("/reservation/(\\d+)").matcher(href);
        assertThat(m.find()).as("Link Book now: %s", href).isTrue();
        Store.set(variable, m.group(1));
        driver.get(href);
        waitVisible(By.tagName("h1"));
    }

    @Step("bấm Book now của phòng <roomId>")
    public void bookRoom(String roomId) {
        String id = Store.resolve(roomId).trim();
        By link = By.xpath("//a[contains(@href,'/reservation/" + id + "?')]");
        WebElement element = wait(10).until(ExpectedConditions.presenceOfElementLocated(link));
        String href = element.getAttribute("href");
        driver.get(href);
        waitVisible(By.tagName("h1"));
    }

    /** Khách chọn theo loại phòng; kiểm tra trang đặt phòng đang mở đúng phòng có mã roomId (đọc từ link /reservation/<mã>). */
    @Step("kiểm tra trang đặt phòng là phòng có mã <roomId>")
    public void verifyReservationRoomId(String roomId) {
        String path = URI.create(driver.getCurrentUrl()).getPath();
        assertThat(path).as("Trang đặt phòng").isEqualTo("/reservation/" + Store.resolve(roomId).trim());
    }

    @Step({"trang đặt phòng hiển thị phòng loại <type>", "kiểm tra trang đặt phòng hiển thị phòng loại <type>"})
    public void verifyRoomType(String type) {
        assertThat(waitVisible(By.tagName("h1")).getText()).as("Tiêu đề trang đặt phòng")
                .containsIgnoringCase(Store.resolve(type).trim());
    }

    // ---------- Các step dùng trong spec Mở form đặt phòng ----------

    @Step("mở trang <page>")
    public void openPage(String page) {
        String name = Store.resolve(page).trim();
        if (name.startsWith("http")) {
            // Đường dẫn đầy đủ, có thể chứa biến dạng ${:SC_xxx}, vd .../reservation/${:SC_roomId}?checkin=...
            driver.get(name);
            waitVisible(By.tagName("body"));
            sleep(1500);
            return;
        }
        if (!name.equalsIgnoreCase("Home")) {
            throw new IllegalArgumentException("Chưa hỗ trợ trang: " + name + ". Dùng \"Home\" hoặc đường dẫn bắt đầu bằng http");
        }
        openHome();
    }

    /** Chọn ngày ở ô "Check In"/"Check Out" trên trang chủ. "[mặc định]" = giữ nguyên ô ngày. */
    @Step("chọn <label> là <date>")
    public void chooseDate(String label, String date) {
        if (!isDefaultDate(date)) {
            typeDate(Store.resolve(label).trim(), date);
        }
    }

    @Step("bấm button <name>")
    public void clickButton(String name) {
        String text = Store.resolve(name).trim();
        By button = By.xpath("//button[normalize-space()='" + text + "'] | //a[normalize-space()='" + text + "']");
        jsClick(wait(10).until(ExpectedConditions.presenceOfElementLocated(button)));
        if (text.equalsIgnoreCase("Check Availability")) {
            waitRoomListMatchesSelectedDates();
        }
    }

    /**
     * Bấm nút (vd "Book now") trên đúng thẻ phòng có mã roomId ở trang chủ.
     * Link "Book now" của mỗi thẻ có dạng /reservation/<mã phòng>?checkin=...&checkout=...
     */
    @Step("bấm button <name> ở phòng có mã <roomId>")
    public void clickButtonOfRoomId(String name, String roomId) {
        String id = Store.resolve(roomId).trim();
        By link = By.xpath("//div[contains(@class,'room-card')]//a[contains(@href,'/reservation/" + id + "?')"
                + " and normalize-space()='" + Store.resolve(name).trim() + "']");
        WebElement element;
        try {
            element = wait(10).until(ExpectedConditions.presenceOfElementLocated(link));
        } catch (org.openqa.selenium.TimeoutException e) {
            throw new AssertionError("Trang chủ không có nút \"" + name + "\" của phòng " + id
                    + " (phòng không tồn tại hoặc không còn trống trong khoảng ngày đã chọn)");
        }
        jsClick(element);
        waitVisible(By.tagName("h1"));
    }

    /** Bấm nút (vd "Book now") trên thẻ phòng ở trang chủ có loại phòng là roomType. */
    @Step({"bấm button <name> ở phòng <roomType>", "bấm button <name> ở phòng có loại phòng <roomType>"})
    public void clickButtonOfRoomType(String name, String roomType) {
        String type = Store.resolve(roomType).trim();
        By link = By.xpath("//div[contains(@class,'room-card')][.//*[normalize-space(text())='" + type + "']]"
                + "//a[normalize-space()='" + Store.resolve(name).trim() + "']");
        List<WebElement> found = wait(10).until(d -> {
            List<WebElement> list = d.findElements(link);
            return list.isEmpty() ? null : list;
        });
        jsClick(found.get(0));
        waitVisible(By.tagName("h1"));
    }

    /**
     * Thanh <label> trên lịch phòng phải phủ đúng các đêm lưu trú: từ ngày nhận đến trước ngày trả.
     * Đọc cả tháng chứa ngày trả để phát hiện trường hợp tô thừa ngày trả.
     */
    @Step({"lịch phòng hiển thị <label> cho các đêm từ <checkin> đến trước ngày <checkout>", "kiểm tra lịch phòng hiển thị <label> cho các đêm từ <checkin> đến trước ngày <checkout>"})
    public void calendarShowsEvent(String label, String checkin, String checkout) {
        LocalDate from = parseDate(checkin, LocalDate.now());
        LocalDate to = parseDate(checkout, LocalDate.now().plusDays(1));
        List<LocalDate> expected = from.datesUntil(to).toList();
        List<LocalDate> window = from.datesUntil(to.plusDays(1)).toList();
        java.util.Set<LocalDate> shown = eventDates(Store.resolve(label).trim(), window);
        shown.removeIf(d -> d.isBefore(from) || d.isAfter(to));
        assertThat(shown).as("Các ngày được tô \"%s\" trên lịch phòng", label).containsExactlyElementsOf(expected);
    }

    /** Thanh <label> trên lịch phòng phải phủ đúng các ngày từ ngày nhận đến hết ngày trả (tính cả ngày trả). */
    @Step({"lịch phòng hiển thị <label> cho các đêm từ <checkin> đến ngày <checkout>", "kiểm tra lịch phòng hiển thị <label> cho các đêm từ <checkin> đến ngày <checkout>"})
    public void calendarShowsEventIncludingCheckout(String label, String checkin, String checkout) {
        LocalDate from = parseDate(checkin, LocalDate.now());
        LocalDate to = parseDate(checkout, LocalDate.now().plusDays(1));
        List<LocalDate> expected = from.datesUntil(to.plusDays(1)).toList();
        java.util.Set<LocalDate> shown = eventDates(Store.resolve(label).trim(), expected);
        shown.removeIf(d -> d.isBefore(from) || d.isAfter(to));
        assertThat(shown).as("Các ngày được tô \"%s\" trên lịch phòng", label).containsExactlyElementsOf(expected);
    }

    @Step({"form thông tin khách hàng hiển thị các ô <first>, <second>, <third>, <fourth>", "kiểm tra form thông tin khách hàng hiển thị các ô <first>, <second>, <third>, <fourth>"})
    public void guestFormShowsFields(String first, String second, String third, String fourth) {
        for (String placeholder : List.of(first, second, third, fourth)) {
            waitVisible(By.xpath("//input[@placeholder='" + Store.resolve(placeholder).trim() + "']"));
        }
    }

    @Step("kiểm tra hiển thị giá <price> mỗi đêm")
    public void verifyPricePerNight(String price) {
        WebElement perNight = waitVisible(By.xpath(
                "//h2[normalize-space()='Book This Room']/..//span[normalize-space()='per night']/.."));
        assertThat(perNight.getText().replaceAll("\\s+", " ").trim()).as("Giá mỗi đêm")
                .isEqualTo("£" + Store.resolve(price).trim() + " per night");
    }

    @Step("kiểm tra tóm tắt giá hiển thị <price> x <nights> đêm là <amount>")
    public void verifyRoomAmount(String price, String nights, String amount) {
        assertSummaryLine("£" + Store.resolve(price).trim() + " x " + Store.resolve(nights).trim() + " nights",
                "£" + Store.resolve(amount).trim());
    }

    @Step("kiểm tra tóm tắt giá hiển thị phí dọn phòng <cleaning>, phí dịch vụ <service> và tổng tiền <total>")
    public void verifyFeesAndTotal(String cleaning, String service, String total) {
        assertSummaryLine("Cleaning fee", "£" + Store.resolve(cleaning).trim());
        assertSummaryLine("Service fee", "£" + Store.resolve(service).trim());
        assertSummaryLine("Total", "£" + Store.resolve(total).trim());
    }

    /** Trong khung Price Summary, dòng có nhãn label phải có số tiền amount ngay bên cạnh. */
    private void assertSummaryLine(String label, String amount) {
        List<String> lines = waitVisible(PRICE_SUMMARY).getText().lines().map(String::trim).toList();
        int i = lines.indexOf(label);
        assertThat(i).as("Tóm tắt giá có dòng \"%s\". Nội dung: %s", label, lines).isGreaterThanOrEqualTo(0);
        assertThat(i + 1 < lines.size() ? lines.get(i + 1) : null).as("Số tiền của \"%s\"", label).isEqualTo(amount);
    }

    @Step({"hiển thị thông báo lỗi phòng không còn tồn tại", "kiểm tra hiển thị thông báo lỗi phòng không còn tồn tại"})
    public void verifyRoomNotExistError() {
        assertThat(waitForAny(ERROR_ALERT, 5))
                .as("Khách phải thấy thông báo lỗi phòng không còn tồn tại. Nội dung khung đặt phòng: %s",
                        driver.findElements(BOOKING_CARD).isEmpty() ? "(không có)"
                                : driver.findElement(By.xpath("//h2[normalize-space()='Book This Room']/..")).getText().lines().limit(6).toList())
                .isTrue();
    }

    private boolean waitForAny(By locator, int seconds) {
        try {
            wait(seconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    // ---------- Trang đặt phòng ----------

    @Step("mở trang đặt phòng <roomId> từ <checkin> đến <checkout>")
    public void openReservation(String roomId, String checkin, String checkout) {
        driver.get(baseUrl() + "/reservation/" + Store.resolve(roomId).trim()
                + "?checkin=" + parseDate(checkin, LocalDate.now()).format(ISO)
                + "&checkout=" + parseDate(checkout, LocalDate.now().plusDays(1)).format(ISO));
        sleep(1500);
    }

    @Step({"trang đặt phòng có ngày nhận <checkin> và ngày trả <checkout>", "kiểm tra trang đặt phòng có ngày nhận <checkin> và ngày trả <checkout>"})
    public void verifyReservationDates(String checkin, String checkout) {
        String query = URI.create(driver.getCurrentUrl()).getQuery();
        assertThat(query).as("URL trang đặt phòng")
                .contains("checkin=" + Store.resolve(checkin))
                .contains("checkout=" + Store.resolve(checkout));
    }

    @Step({"khung đặt phòng được hiển thị", "kiểm tra khung đặt phòng được hiển thị"})
    public void bookingCardVisible() {
        waitVisible(BOOKING_CARD);
    }

    @Step({"khung đặt phòng không được hiển thị", "kiểm tra khung đặt phòng không được hiển thị"})
    public void bookingCardNotVisible() {
        sleep(3000);
        assertThat(driver.findElements(BOOKING_CARD)).as("Khung Book This Room").isEmpty();
        assertThat(driver.findElements(RESERVE_BUTTON)).as("Nút Reserve Now").isEmpty();
    }

    @Step({"tóm tắt giá hiển thị <nights> đêm", "kiểm tra tóm tắt giá hiển thị <nights> đêm"})
    public void verifyNights(int nights) {
        String text = waitVisible(PRICE_SUMMARY).getText();
        Matcher m = Pattern.compile("x\\s*(-?\\d+)\\s*night").matcher(text);
        assertThat(m.find()).as("Tóm tắt giá: %s", text).isTrue();
        assertThat(Integer.parseInt(m.group(1))).as("Số đêm trong tóm tắt giá").isEqualTo(nights);
    }

    @Step({"tóm tắt giá hiển thị đúng với giá phòng <price> trong <nights> đêm, phí dọn phòng <cleaning> và phí dịch vụ <service>", "kiểm tra tóm tắt giá hiển thị đúng với giá phòng <price> trong <nights> đêm, phí dọn phòng <cleaning> và phí dịch vụ <service>"})
    public void verifyPriceSummary(String price, int nights, int cleaning, int service) {
        int roomPrice = new java.math.BigDecimal(Store.resolve(price).trim()).intValueExact();
        int stay = roomPrice * nights;
        List<String> lines = waitVisible(PRICE_SUMMARY).getText().lines().map(String::trim).toList();
        assertThat(lines).as("Tóm tắt giá").containsExactly(
                "Price Summary",
                "£" + roomPrice + " x " + nights + " nights", "£" + stay,
                "Cleaning fee", "£" + cleaning,
                "Service fee", "£" + service,
                "Total", "£" + (stay + cleaning + service));
    }

    // ---------- Lịch phòng ----------

    @Step({"lịch phòng hiển thị Unavailable cho các đêm từ <checkin> đến <checkout>", "kiểm tra lịch phòng hiển thị Unavailable cho các đêm từ <checkin> đến <checkout>"})
    public void calendarShowsUnavailable(String checkin, String checkout) {
        List<LocalDate> nights = nights(checkin, checkout);
        assertThat(unavailableDates(nights)).as("Các đêm Unavailable trên lịch phòng").containsAll(nights);
    }

    @Step({"lịch phòng không hiển thị Unavailable cho các đêm từ <checkin> đến <checkout>", "kiểm tra lịch phòng không hiển thị Unavailable cho các đêm từ <checkin> đến <checkout>"})
    public void calendarShowsAvailable(String checkin, String checkout) {
        List<LocalDate> nights = nights(checkin, checkout);
        assertThat(unavailableDates(nights)).as("Các đêm Unavailable trên lịch phòng").doesNotContainAnyElementsOf(nights);
    }

    /** Các đêm lưu trú: từ ngày nhận đến trước ngày trả (ngày trả không tính là một đêm). */
    private static List<LocalDate> nights(String checkin, String checkout) {
        LocalDate from = parseDate(checkin, LocalDate.now());
        LocalDate to = parseDate(checkout, LocalDate.now().plusDays(1));
        return from.datesUntil(to).toList();
    }

    /** Đọc các ngày bị phủ bởi thanh "Unavailable" trong các tháng chứa những đêm cần kiểm tra. */
    private java.util.Set<LocalDate> unavailableDates(List<LocalDate> nights) {
        return eventDates("Unavailable", nights);
    }

    /** Đọc các ngày bị phủ bởi thanh có chữ <label> ("Unavailable", "Selected"...) trong các tháng chứa các ngày cho trước. */
    private java.util.Set<LocalDate> eventDates(String label, List<LocalDate> days) {
        java.util.Set<LocalDate> result = new java.util.TreeSet<>();
        days.stream().map(java.time.YearMonth::from).distinct().forEach(month -> {
            showCalendarMonth(month);
            result.addAll(readEventDatesOnScreen(month, label));
        });
        return result;
    }

    private void showCalendarMonth(java.time.YearMonth target) {
        DateTimeFormatter label = DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.ENGLISH);
        for (int i = 0; i < 60; i++) {
            java.time.YearMonth shown = java.time.YearMonth.parse(
                    waitVisible(By.cssSelector(".rbc-toolbar-label")).getText().trim(), label);
            if (shown.equals(target)) {
                sleep(800); // chờ lịch vẽ xong các thanh Unavailable
                return;
            }
            String button = shown.isBefore(target) ? "Next" : "Back";
            jsClick(driver.findElement(By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='" + button + "']")));
            sleep(300);
        }
        throw new IllegalStateException("Không chuyển được lịch tới tháng " + target);
    }

    private java.util.Set<LocalDate> readEventDatesOnScreen(java.time.YearMonth month, String label) {
        // Gán ngày cho từng ô: ô "off-range" trước ngày 1 thuộc tháng trước, sau đó thuộc tháng sau
        List<WebElement> cells = driver.findElements(By.cssSelector(".rbc-month-view .rbc-date-cell"));
        List<LocalDate> dates = new java.util.ArrayList<>();
        boolean seenInRange = false;
        for (WebElement cell : cells) {
            int day = Integer.parseInt(cell.getText().trim());
            boolean offRange = cell.getAttribute("class").contains("rbc-off-range");
            if (!offRange) {
                seenInRange = true;
                dates.add(month.atDay(day));
            } else {
                dates.add(seenInRange ? month.plusMonths(1).atDay(day) : month.minusMonths(1).atDay(day));
            }
        }
        // Một ô bị phủ nếu tâm ô nằm trong thanh sự kiện và thanh nằm trong hàng (tuần) của ô
        List<Integer> rowTops = cells.stream().map(c -> c.getRect().getY()).distinct().sorted().toList();
        int rowHeight = rowTops.size() > 1 ? rowTops.get(1) - rowTops.get(0) : 100;
        java.util.Set<LocalDate> covered = new java.util.TreeSet<>();
        for (WebElement event : driver.findElements(By.cssSelector(".rbc-month-view .rbc-event"))) {
            if (!event.getText().contains(label)) {
                continue;
            }
            org.openqa.selenium.Rectangle e = event.getRect();
            for (int i = 0; i < cells.size(); i++) {
                org.openqa.selenium.Rectangle c = cells.get(i).getRect();
                int centerX = c.getX() + c.getWidth() / 2;
                boolean sameRow = e.getY() >= c.getY() && e.getY() < c.getY() + rowHeight;
                if (sameRow && centerX >= e.getX() && centerX <= e.getX() + e.getWidth()) {
                    covered.add(dates.get(i));
                }
            }
        }
        return covered;
    }

    @Step("bấm Reserve Now")
    public void clickReserve() {
        jsClick(waitVisible(RESERVE_BUTTON));
        sleep(500);
    }

    /** Bấm một nút nhiều lần liên tiếp thật nhanh (vd khách bấm Reserve Now liên tục). */
    @Step("bấm button <name> <times> lần liên tiếp")
    public void clickButtonManyTimes(String name, int times) {
        String text = Store.resolve(name).trim();
        WebElement button = wait(10).until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[normalize-space()='" + text + "']")));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'}); for (let i = 0; i < arguments[1]; i++) { arguments[0].click(); }",
                button, times);
    }

    @Step("bấm Reserve Now <times> lần liên tiếp")
    public void clickReserveManyTimes(int times) {
        WebElement button = waitVisible(RESERVE_BUTTON);
        ((JavascriptExecutor) driver).executeScript(
                "for (let i = 0; i < arguments[1]; i++) { arguments[0].click(); }", button, times);
    }

    @Step("bấm Cancel")
    public void clickCancel() {
        jsClick(waitVisible(CANCEL_BUTTON));
        sleep(500);
    }

    @Step({"form thông tin khách được hiển thị", "kiểm tra form thông tin khách được hiển thị"})
    public void guestFormVisible() {
        for (String name : FIELDS.values()) {
            waitVisible(By.name(name));
        }
    }

    @Step({"form thông tin khách không được hiển thị", "kiểm tra form thông tin khách không được hiển thị"})
    public void guestFormNotVisible() {
        assertThat(driver.findElements(By.name("firstname"))).as("Form thông tin khách").isEmpty();
        waitVisible(RESERVE_BUTTON);
    }

    // ---------- Nhập thông tin khách ----------

    @Step("nhập thông tin khách <table>")
    public void fillGuest(Table table) {
        for (TableRow row : TableUtil.rows(table)) {
            typeInto(row.getCell("ô"), Store.resolve(row.getCell("giá trị")));
        }
    }

    @Step("nhập <field> là <value>")
    public void typeField(String field, String value) {
        typeInto(field, Store.resolve(value));
    }

    /** Nhập 4 ô của form theo cách nhập: "Bàn phím" (gõ từng ký tự) hoặc "Copy/paste" (dán từ clipboard). */
    @Step("nhập thông tin khách bằng <method>: tên <firstname> họ <lastname> email <email> số điện thoại <phone>")
    public void fillGuestBy(String method, String firstname, String lastname, String email, String phone) {
        String how = Store.resolve(method).trim().toLowerCase();
        Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("Firstname", firstname);
        values.put("Lastname", lastname);
        values.put("Email", email);
        values.put("Phone", phone);
        values.forEach((field, value) -> {
            switch (how) {
                case "bàn phím", "ban phim", "keyboard" -> typeField(field, value);
                case "copy/paste", "paste" -> pasteField(field, value);
                default -> throw new IllegalArgumentException("Cách nhập không hỗ trợ: " + method
                        + ". Dùng \"Bàn phím\" hoặc \"Copy/paste\"");
            }
        });
    }

    @Step("nhập <field> bằng cách copy/paste giá trị <value>")
    public void pasteField(String field, String value) {
        WebElement input = field(field);
        clear(input);
        // Gõ giá trị, cắt vào clipboard (Cmd/Ctrl+X) rồi dán lại (Cmd/Ctrl+V)
        input.sendKeys(Store.resolve(value));
        input.sendKeys(Keys.chord(MODIFIER, "a"));
        input.sendKeys(Keys.chord(MODIFIER, "x"));
        assertThat(input.getAttribute("value")).as("Ô %s sau khi cắt", field).isEmpty();
        input.sendKeys(Keys.chord(MODIFIER, "v"));
    }

    @Step({"ô <field> có giá trị <value>", "kiểm tra ô <field> có giá trị <value>"})
    public void verifyFieldValue(String field, String value) {
        assertThat(field(field).getAttribute("value")).isEqualTo(Store.resolve(value));
    }

    // ---------- Mạng ----------

    @Step("ngắt kết nối mạng")
    public void goOffline() {
        ChromiumNetworkConditions conditions = new ChromiumNetworkConditions();
        conditions.setOffline(true);
        ((ChromeDriver) driver).setNetworkConditions(conditions);
    }

    @Step("khôi phục kết nối mạng")
    public void goOnline() {
        ((ChromeDriver) driver).deleteNetworkConditions();
    }

    // ---------- Kết quả ----------

    @Step({"hiển thị xác nhận đặt phòng từ <checkin> đến <checkout>", "kiểm tra hiển thị xác nhận đặt phòng từ <checkin> đến <checkout>"})
    public void verifyConfirmation(String checkin, String checkout) {
        waitVisible(CONFIRMATION);
        // Trang xác nhận hiển thị ngày dạng yyyy-MM-dd, spec có thể viết dd/MM/yyyy
        String dates = parseDate(checkin, LocalDate.now()).format(ISO) + " - "
                + parseDate(checkout, LocalDate.now().plusDays(1)).format(ISO);
        assertThat(driver.findElement(By.tagName("body")).getText()).as("Trang xác nhận").contains(dates);
    }

    @Step({"không hiển thị xác nhận đặt phòng", "kiểm tra không hiển thị xác nhận đặt phòng"})
    public void verifyNoConfirmation() {
        waitForBookingResponse();
        assertThat(driver.findElements(CONFIRMATION)).as("Thông báo Booking Confirmed").isEmpty();
    }

    /** Trang lỗi khi website không xử lý được phản hồi (vd đặt trùng lịch): "This page couldn’t load". */
    private static final By PAGE_CRASH = By.xpath("//*[contains(normalize-space(),'This page couldn')]");

    /**
     * Sau khi bấm Reserve Now, chờ tới khi website phản hồi bằng 1 trong 3 trạng thái:
     * "Booking Confirmed", khung lỗi màu đỏ, hoặc trang "This page couldn’t load".
     * Phản hồi lúc nào thì chạy tiếp lúc đó; tối đa explicit_wait giây (vd khi mất mạng thì không có trạng thái nào).
     */
    private void waitForBookingResponse() {
        try {
            wait(Integer.parseInt(System.getenv().getOrDefault("explicit_wait", "10"))).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(CONFIRMATION),
                    ExpectedConditions.visibilityOfElementLocated(ERROR_ALERT),
                    ExpectedConditions.presenceOfElementLocated(PAGE_CRASH)));
        } catch (org.openqa.selenium.TimeoutException e) {
            // Không có phản hồi nào trong thời gian chờ: vẫn kiểm tra tiếp như bình thường
        }
    }

    @Step({"hiển thị thông báo lỗi <message>", "kiểm tra hiển thị thông báo lỗi <message>"})
    public void verifyErrorMessage(String message) {
        // Có thể ghi nhiều thông báo cách nhau bằng dấu phẩy; website hiện mỗi lỗi một dòng, thứ tự ngẫu nhiên
        String alert = waitVisible(ERROR_ALERT).getText();
        for (String expected : Store.resolve(message).split(",")) {
            assertThat(alert).as("Khung thông báo lỗi").contains(expected.trim());
        }
    }

    @Step({"hiển thị các thông báo lỗi <table>", "kiểm tra hiển thị các thông báo lỗi <table>"})
    public void verifyErrorMessages(Table table) {
        String text = waitVisible(ERROR_ALERT).getText();
        for (TableRow row : TableUtil.rows(table)) {
            assertThat(text).contains(row.getCell("thông báo"));
        }
    }

    @Step({"hiển thị thông báo lỗi cho khách", "kiểm tra hiển thị thông báo lỗi cho khách"})
    public void verifyAnyErrorMessage() {
        assertThat(driver.findElements(ERROR_ALERT))
                .as("Khách phải thấy thông báo lỗi. Nội dung trang: %s",
                        driver.findElement(By.tagName("body")).getText().lines().limit(3).toList())
                .isNotEmpty();
    }

    // ---------- Hàm hỗ trợ ----------

    private void typeDate(String label, String date) {
        LocalDate value = parseDate(date, null);
        WebElement input = dateInput(label);
        clear(input);
        input.sendKeys(value.format(UI_DATE));
        input.sendKeys(Keys.ENTER);
    }

    private static final String DEFAULT_DATE = "[mặc định]";

    private static boolean isDefaultDate(String value) {
        return DEFAULT_DATE.equals(Store.resolve(value).trim());
    }

    /**
     * Đọc ngày viết trong spec: dd/MM/yyyy (như trên giao diện) hoặc yyyy-MM-dd, có thể là biến/ngày động.
     * "[mặc định]" = giá trị mặc định của ô ngày ở trang chủ (truyền vào defaultValue).
     */
    private static LocalDate parseDate(String value, LocalDate defaultValue) {
        String text = Store.resolve(value).trim();
        if (DEFAULT_DATE.equals(text)) {
            if (defaultValue == null) {
                throw new IllegalArgumentException("Không dùng được " + DEFAULT_DATE + " ở đây");
            }
            return defaultValue;
        }
        return text.contains("/") ? LocalDate.parse(text, UI_DATE) : LocalDate.parse(text, ISO);
    }

    private void typeInto(String field, String value) {
        WebElement input = field(field);
        clear(input);
        input.sendKeys(value);
    }

    private WebElement field(String field) {
        String name = FIELDS.get(field.trim().toLowerCase());
        if (name == null) {
            throw new IllegalArgumentException("Không có ô '" + field + "'. Dùng: " + FIELDS.keySet());
        }
        WebElement input = waitVisible(By.name(name));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].focus();", input);
        return input;
    }

    private void clear(WebElement input) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].focus();", input);
        input.sendKeys(Keys.chord(MODIFIER, "a"), Keys.BACK_SPACE);
    }

    /** Click bằng JavaScript vì thanh menu cố định ở đầu trang hay che mất phần tử. */
    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", element);
    }

    private WebElement waitVisible(By locator) {
        return wait(Integer.parseInt(System.getenv().getOrDefault("explicit_wait", "10")))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private WebDriverWait wait(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    private static String baseUrl() {
        return System.getenv().getOrDefault("base_url", "https://automationintesting.online");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
