import com.jayway.jsonpath.JsonPath;
import com.thoughtworks.gauge.Gauge;
import com.thoughtworks.gauge.Step;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Dọn dữ liệu sau mỗi scenario. Không báo lỗi khi không có gì để xoá,
 * để bước teardown luôn chạy được kể cả khi scenario fail giữa chừng.
 * Chỉ xoá booking do chính test tạo ra (lọc theo họ ngẫu nhiên hoặc theo id đã lưu).
 */
public class CleanupStep {

    @Step("dọn dẹp booking của khách có <field> là <value>")
    public void cleanupByField(String field, String value) throws IOException, InterruptedException {
        String name = Store.resolveOrNull(value);
        if (name == null || name.isBlank()) {
            return;
        }
        String token = AdminApi.login();
        HttpResponse<String> all = AdminApi.send(AdminApi.request("/booking").header("Cookie", token).GET());
        List<Integer> ids = JsonPath.read(all.body(), "$.bookings[?(@." + field.trim() + " == '" + name.replace("'", "\\'") + "')].bookingid");
        for (Integer id : ids) {
            delete(token, String.valueOf(id));
        }
    }

    /**
     * Chỉ xoá booking khớp đủ phòng + ngày nhận + tên + họ, để không đụng booking của người khác
     * khi test dùng tên thật (vd "Thy Nguyen").
     */
    @Step("dọn dẹp booking phòng <roomId> ngày nhận <checkin> của khách <firstname> <lastname>")
    public void cleanupExactBooking(String roomId, String checkin, String firstname, String lastname)
            throws IOException, InterruptedException {
        String first = Store.resolveOrNull(firstname);
        String last = Store.resolveOrNull(lastname);
        String date = Store.resolveOrNull(checkin);
        if (first == null || last == null || date == null) {
            Gauge.writeMessage("Bỏ qua dọn dẹp: chưa gán đủ biến tên/họ/ngày nhận (" + firstname + ", " + lastname + ", " + checkin + ")");
            return;
        }
        date = date.trim();
        String isoDate = date.contains("/")
                ? java.time.LocalDate.parse(date, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")).toString()
                : date;
        String token = AdminApi.login();
        HttpResponse<String> all = AdminApi.send(AdminApi.request("/booking?roomid=" + Store.resolve(roomId).trim())
                .header("Cookie", token).GET());
        List<Object> bookings = JsonPath.read(all.body(), "$.bookings[*]");
        for (Object b : bookings) {
            java.util.Map<?, ?> m = (java.util.Map<?, ?>) b;
            java.util.Map<?, ?> dates = (java.util.Map<?, ?>) m.get("bookingdates");
            if (first.equals(m.get("firstname")) && last.equals(m.get("lastname"))
                    && isoDate.equals(dates.get("checkin"))) {
                delete(token, String.valueOf(m.get("bookingid")));
            }
        }
    }

    @Step("dọn dẹp booking có id <bookingId>")
    public void cleanupById(String bookingId) throws IOException, InterruptedException {
        String id = Store.resolveOrNull(bookingId);
        if (id == null || id.isBlank()) {
            return;
        }
        delete(AdminApi.login(), id);
    }

    /** Xoá phòng test nếu vẫn còn (vd scenario fail trước bước admin xoá phòng). Bỏ qua nếu phòng đã bị xoá. */
    @Step("dọn dẹp phòng có id <roomId>")
    public void cleanupRoom(String roomId) throws IOException, InterruptedException {
        String id = Store.resolveOrNull(roomId);
        if (id == null || id.isBlank()) {
            return;
        }
        HttpResponse<String> res = AdminApi.send(AdminApi.request("/room/" + id.trim())
                .header("Cookie", AdminApi.login()).DELETE());
        Gauge.writeMessage("Dọn dẹp phòng " + id + ": HTTP " + res.statusCode());
    }

    private void delete(String token, String id) throws IOException, InterruptedException {
        HttpResponse<String> res = AdminApi.send(AdminApi.request("/booking/" + id).header("Cookie", token).DELETE());
        Gauge.writeMessage("Dọn dẹp booking " + id + ": HTTP " + res.statusCode());
    }
}
