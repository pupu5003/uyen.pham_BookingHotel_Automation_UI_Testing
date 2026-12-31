import com.google.gson.JsonObject;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.Table;

/**
 * Ví dụ step nghiệp vụ: đổi bảng key/value tiếng Việt thành JSON rồi lưu vào biến.
 * Dùng tiếp với step: * với body từ biến ":SC_xxx"
 */
public class DemoStep {

    @Step("chuyển thông tin đặt phòng thành json và lưu vào <variable> <table>")
    public void func1(String variable, Table table) {
        var json = new JsonObject();
        var dates = new JsonObject();
        for (var row : TableUtil.rows(table)) {
            var field = row.getCell("key").trim();
            var value = Store.resolve(row.getCell("value"));
            switch (field.toLowerCase()) {
                case "phòng", "phong" -> json.addProperty("roomid", Integer.parseInt(value.trim()));
                case "tên", "ten" -> json.addProperty("firstname", value);
                case "họ", "ho" -> json.addProperty("lastname", value);
                case "email" -> json.addProperty("email", value);
                case "số điện thoại", "sdt" -> json.addProperty("phone", value);
                case "đặt cọc", "dat coc" -> json.addProperty("depositpaid", Boolean.parseBoolean(value.trim()));
                case "ngày nhận phòng", "checkin" -> dates.addProperty("checkin", value);
                case "ngày trả phòng", "checkout" -> dates.addProperty("checkout", value);
                default -> throw new IllegalArgumentException("Không hỗ trợ trường: " + field);
            }
        }
        if (dates.size() > 0) {
            json.add("bookingdates", dates);
        }
        Store.set(variable, json.toString());
    }
}
