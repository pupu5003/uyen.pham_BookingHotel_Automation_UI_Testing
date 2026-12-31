# BookingHotel – Automation UI Testing

Bộ test tự động giao diện cho luồng **đặt phòng** của trang [automationintesting.online](https://automationintesting.online) (Shady Meadows B&B), viết bằng **Gauge + Java + Selenium**.

## Phạm vi kiểm thử

### Đối tượng kiểm thử

Luồng khách đặt phòng trên giao diện web, gồm 6 bước. Mỗi bước có spec riêng cho trường hợp thành công, thất bại và hủy:

1. Mở form đặt phòng
2. Thông tin giá tiền
3. Thông tin khách
4. Thời gian lưu trú
5. Xác nhận đặt phòng
6. Thông tin sau khi đặt phòng

### Quy tắc nghiệp vụ được kiểm tra

Các quy tắc lấy từ mindmap thiết kế Test Scenario (đối tượng Booking, Phòng, Lịch phòng, Kết quả đặt phòng).

| Quy tắc | Spec kiểm tra |
|---|---|
| Phòng được chọn phải tồn tại | `01_mo_form_dat_phong_*` |
| Giá hiển thị đúng theo loại phòng và số đêm (giá × số đêm + phí dọn phòng + phí dịch vụ) | `02_thong_tin_gia_tien` |
| Tên bắt buộc, dài 3–18 ký tự | `03_thong_tin_khach_*` |
| Họ bắt buộc, dài 3–30 ký tự | `03_thong_tin_khach_*` |
| Email bắt buộc, đúng định dạng | `03_thong_tin_khach_*` |
| Số điện thoại bắt buộc, dài 11–21 ký tự | `03_thong_tin_khach_*` |
| Ngày trả phải sau ngày nhận; ngày trả không tính là một đêm lưu trú | `04_thoi_gian_luu_tru_*` |
| Phòng phải còn trống trong toàn bộ khoảng lưu trú, không đặt trùng lịch | `04_thoi_gian_luu_tru_*` |
| Đặt thành công thì tạo booking đúng phòng, đúng ngày, đúng họ tên khách | `05_xac_nhan_dat_phong_thanh_cong`, `06_thong_tin_sau_dat_phong_thanh_cong` |
| Đặt thành công thì lịch phòng có thêm các đêm vừa đặt | `06_thong_tin_sau_dat_phong_thanh_cong` |
| Đặt thất bại hoặc hủy thì không tạo booking, lịch phòng giữ nguyên | `05_xac_nhan_dat_phong_that_bai`, `05_xac_nhan_dat_phong_huy`, `06_thong_tin_sau_dat_phong_that_bai`, `06_thong_tin_sau_dat_phong_huy` |

### Danh sách Scenario

| Bước | Spec | Scenario | Dữ liệu kiểm tra |
|---|---|---|---|
| 1 | `01_mo_form_dat_phong_thanh_cong` | Mở form khi phòng tồn tại và khách đã chọn ngày nhận, ngày trả | 3 loại phòng × 3 cách chọn ngày: chọn cả hai ngày, giữ ngày mặc định, chỉ chọn ngày trả |
| 1 | `01_mo_form_dat_phong_that_bai` | Admin xoá phòng lúc khách đang xem lịch | |
| 2 | `02_thong_tin_gia_tien` | Khách chọn các loại phòng khác nhau | Single, Double, Suite |
| 2 | `02_thong_tin_gia_tien` | Khách chọn số đêm lưu trú khác nhau | 1 đêm, 5 đêm, 30 đêm |
| 3 | `03_thong_tin_khach_thanh_cong` | Thông tin khách hợp lệ | Giá trị biên nhỏ nhất, ở giữa và lớn nhất của từng trường (10 dòng) |
| 3 | `03_thong_tin_khach_thanh_cong` | Khách nhập thông tin bằng nhiều cách | Gõ bàn phím, copy/paste |
| 3 | `03_thong_tin_khach_thanh_cong` | Khách sửa thông tin bị báo lỗi và bấm Reserve Now lại | |
| 3 | `03_thong_tin_khach_that_bai` | Thông tin khách không hợp lệ | Để trống, chỉ có khoảng trắng, ngoài biên, sai định dạng email (18 dòng); kiểm tra đúng nội dung thông báo lỗi |
| 4 | `04_thoi_gian_luu_tru_thanh_cong` | Phòng còn trống trong thời gian lưu trú đã chọn | Chưa có booking, trước/sau booking hiện có, ngày trả hoặc ngày nhận chạm ngày của booking hiện có (5 dòng) |
| 4 | `04_thoi_gian_luu_tru_that_bai` | Thời gian lưu trú không hợp lệ | Ngày trả trước ngày nhận, ngày trả bằng ngày nhận |
| 4 | `04_thoi_gian_luu_tru_that_bai` | Thời gian lưu trú trùng lịch booking hiện có | Trùng khớp, nằm trong, bao trùm, giao đầu, giao cuối |
| 4 | `04_thoi_gian_luu_tru_that_bai` | Khách khác đặt cùng phòng, trùng ngày trước lúc khách bấm Reserve Now | |
| 5 | `05_xac_nhan_dat_phong_thanh_cong` | Khách nhập đủ thông tin hợp lệ và bấm Reserve Now | |
| 5 | `05_xac_nhan_dat_phong_thanh_cong` | Khách bấm Reserve Now nhiều lần liên tiếp | |
| 5 | `05_xac_nhan_dat_phong_that_bai` | Khách bị mất mạng lúc bấm Reserve Now | |
| 5 | `05_xac_nhan_dat_phong_huy` | Khách bấm Cancel trên form | |
| 6 | `06_thong_tin_sau_dat_phong_thanh_cong` | Booking Confirmed hiển thị đúng thời gian lưu trú | |
| 6 | `06_thong_tin_sau_dat_phong_thanh_cong` | Lịch phòng hiển thị thêm các đêm Unavailable | |
| 6 | `06_thong_tin_sau_dat_phong_that_bai` | Lịch phòng giữ nguyên | |
| 6 | `06_thong_tin_sau_dat_phong_that_bai` | Form giữ nguyên thông tin khách khi thông tin không hợp lệ / khi trùng lịch | |
| 6 | `06_thong_tin_sau_dat_phong_huy` | Lịch phòng giữ nguyên sau khi hủy | |

Dữ liệu được thiết kế theo **giá trị biên** và **phân vùng tương đương**. Ngày lưu trú luôn tính tương đối so với ngày chạy test (ví dụ `:now_[+3+2+2]_[yyyy-MM-dd]`), nên test chạy lại được vào bất kỳ ngày nào.

### Cách xác minh kết quả

- **Trên giao diện:** kiểm tra thông báo "Booking Confirmed", thông báo lỗi, giá trị trong form, giá tiền và các ngày được tô trên lịch phòng.
- **Qua API của trang:** sau mỗi lần đặt phòng, gọi API admin để đối chiếu booking có thực sự được tạo hay không (đúng phòng, ngày, họ tên) và lịch phòng có đổi đúng không.
- **Dọn dữ liệu:** các spec có tạo dữ liệu đều có phần teardown xoá booking/phòng đã tạo, để lần chạy sau không bị ảnh hưởng.

### Ngoài phạm vi

- Test API độc lập (đã thực hiện riêng)
- Trang quản trị (admin), form liên hệ
- Hiển thị thông tin chi tiết phòng (hình ảnh, mô tả, tiện nghi)
- Hiệu năng, bảo mật, trình duyệt khác Chrome và giao diện mobile

## Tóm tắt kết quả

> Lần chạy gần nhất: **31/12/2026 11:56** · môi trường `default` · tổng thời gian **9 phút 01 giây**
>
> Report HTML đầy đủ của Gauge: [`reports/html-report/index.html`](reports/html-report/index.html). Report có từng step và ảnh chụp màn hình khi lỗi; sau khi clone, mở file này bằng trình duyệt để xem.

| Chỉ số | Đạt | Lỗi | Tổng | Tỉ lệ đạt |
|---|---:|---:|---:|---:|
| Spec | 6 | 7 | 13 | 46% |
| Lượt chạy scenario | 50 | 14 | 64 | 78% |

Mỗi dòng trong bảng dữ liệu của scenario được tính là một lượt chạy riêng, nên 22 scenario trong spec thành 64 lượt chạy.

### Kết quả theo spec

| # | Spec | Nội dung | Đạt | Lỗi | Kết quả |
|---|---|---|---:|---:|:---:|
| 01 | `01_mo_form_dat_phong_thanh_cong` | Mở form đặt phòng thành công | 2 | 1 | ❌ |
| 01 | `01_mo_form_dat_phong_that_bai` | Mở form đặt phòng thất bại | 0 | 1 | ❌ |
| 02 | `02_thong_tin_gia_tien` | Thông tin giá tiền hiển thị đúng | 6 | 0 | ✅ |
| 03 | `03_thong_tin_khach_thanh_cong` | Thông tin khách hợp lệ | 13 | 0 | ✅ |
| 03 | `03_thong_tin_khach_that_bai` | Thông tin khách không hợp lệ | 18 | 0 | ✅ |
| 04 | `04_thoi_gian_luu_tru_thanh_cong` | Thời gian lưu trú hợp lệ | 4 | 1 | ❌ |
| 04 | `04_thoi_gian_luu_tru_that_bai` | Thời gian lưu trú không hợp lệ / trùng lịch | 0 | 8 | ❌ |
| 05 | `05_xac_nhan_dat_phong_thanh_cong` | Xác nhận đặt phòng thành công | 1 | 1 | ❌ |
| 05 | `05_xac_nhan_dat_phong_that_bai` | Xác nhận đặt phòng thất bại | 0 | 1 | ❌ |
| 05 | `05_xac_nhan_dat_phong_huy` | Hủy đặt phòng | 1 | 0 | ✅ |
| 06 | `06_thong_tin_sau_dat_phong_thanh_cong` | Sau khi đặt phòng thành công | 2 | 0 | ✅ |
| 06 | `06_thong_tin_sau_dat_phong_that_bai` | Sau khi đặt phòng thất bại | 2 | 1 | ❌ |
| 06 | `06_thong_tin_sau_dat_phong_huy` | Sau khi hủy đặt phòng | 1 | 0 | ✅ |

### Chi tiết lỗi

| Spec | Scenario | Step lỗi | Thực tế |
|---|---|---|---|
| `04_thoi_gian_luu_tru_that_bai` | Ngày lưu trú không hợp lệ (2 dòng: ngày trả trước / bằng ngày nhận), trùng lịch booking hiện có (5 dòng: trùng khớp, nằm trong, bao trùm, giao đầu, giao cuối), khách khác đặt trùng ngày trước lúc bấm Reserve Now | kiểm tra hiển thị thông báo lỗi cho khách | Trang bị crash với nội dung *"This page couldn't load"* thay vì hiện thông báo lỗi cho khách **(8 lượt)** |
| `01_mo_form_dat_phong_thanh_cong` | Mở form khi khách chỉ chọn Ngày trả (phòng Suite) | kiểm tra lịch phòng hiển thị "Selected" … | Lịch chỉ tô "Selected" từ 31/12 đến 02/01, thiếu ngày trả 03/01 |
| `01_mo_form_dat_phong_that_bai` | Admin xoá phòng lúc khách đang xem lịch | kiểm tra hiển thị thông báo lỗi phòng không còn tồn tại | Khung đặt phòng vẫn hiện giá bình thường (£100 x 3 đêm), không có thông báo phòng không còn tồn tại |
| `04_thoi_gian_luu_tru_thanh_cong` | Phòng còn trống trong thời gian đã chọn (1/5 dòng) | kiểm tra hiển thị xác nhận đặt phòng | Không hiện "Booking Confirmed" sau 10 giây chờ |
| `05_xac_nhan_dat_phong_thanh_cong` | Khách bấm Reserve Now nhiều lần liên tiếp | kiểm tra hiển thị xác nhận đặt phòng | Không hiện "Booking Confirmed" sau 10 giây chờ |
| `05_xac_nhan_dat_phong_that_bai` | Khách bị mất mạng lúc bấm Reserve Now | hiển thị thông báo lỗi cho khách | Trang chỉ còn tiêu đề (Shady Meadows B&B, Rooms, Booking), không có thông báo lỗi |
| `06_thong_tin_sau_dat_phong_that_bai` | Form giữ nguyên thông tin khách khi trùng lịch booking hiện có | kiểm tra ô "Firstname" có giá trị … | Form thông tin khách không còn hiển thị (không tìm thấy ô `firstname`) |

**Nhận định:**
- Nhóm lỗi lớn nhất (8/14 lượt) là trang web crash khi khách đặt ngày không hợp lệ hoặc trùng lịch. Đây là lỗi của trang web: hệ thống không chặn và báo lỗi cho khách.
- Các lỗi "Booking Confirmed" không hiện cần xem lại ảnh chụp màn hình để phân biệt lỗi của trang với việc test chờ chưa đủ lâu.

## Cài đặt

### Yêu cầu

- Java 17 trở lên
- Maven 3.x
- [Gauge](https://gauge.org) 1.6 trở lên, kèm plugin `java` và `html-report`
- Google Chrome. Selenium tự tải ChromeDriver phù hợp, không cần cài riêng.

### Các bước

**1. Tải mã nguồn**

```bash
git clone https://github.com/pupu5003/BookingHotel_Automation_UI_Testing.git
cd BookingHotel_Automation_UI_Testing
```

**2. Cài Gauge và plugin**

```bash
# macOS
brew install gauge
# Windows / Linux: xem https://docs.gauge.org/getting_started/installing-gauge

gauge install java
gauge install html-report
```

**3. Tải thư viện Java**

```bash
mvn test-compile
```

**4. Tạo file tài khoản admin**

Các bước chuẩn bị dữ liệu, xác minh qua API và dọn dữ liệu cần đăng nhập admin.

```bash
cp env/default/admin.properties.example env/default/admin.properties
```

Sau đó mở `env/default/admin.properties` và điền `admin_username`, `admin_password`. File này đã nằm trong `.gitignore` nên không bị đưa lên git.

**5. (Tuỳ chọn) Chỉnh cấu hình** trong `env/default/booking.properties`:

| Khoá | Ý nghĩa | Mặc định |
|---|---|---|
| `base_url` | Địa chỉ trang web cần test | `https://automationintesting.online` |
| `headless` | `true` để chạy Chrome không hiện cửa sổ | `false` |
| `explicit_wait` | Số giây chờ tối đa cho mỗi phần tử | `10` |

## Cách chạy

```bash
# Chạy toàn bộ (qua Maven)
mvn test

# Chạy toàn bộ (qua Gauge)
gauge run specs

# Chạy một spec
gauge run specs/ui/02_thong_tin_gia_tien.spec

# Chạy một scenario (thêm số dòng của tiêu đề "##")
gauge run specs/ui/01_mo_form_dat_phong_thanh_cong.spec:17

# Chạy theo tag, ví dụ chỉ các spec về thông tin khách
gauge run --tags "guest-info" specs

# Chạy lại các scenario bị lỗi ở lần chạy trước
gauge run --failed
```

Các tag theo nhóm chức năng: `open-form`, `price`, `guest-info`, `stay-dates`, `confirm`, `after-booking`.

### Báo cáo

Sau mỗi lần chạy, Gauge tạo report HTML tại `reports/html-report/index.html` và ghi đè report cũ. Report có kết quả từng spec, scenario, step và ảnh chụp màn hình khi step bị lỗi. Log chi tiết nằm trong `logs/`.

Report của lần chạy được tóm tắt ở trên đã được đưa vào repo trong thư mục [`reports/html-report/`](reports/html-report/).

## Cấu trúc thư mục

```
specs/ui/          Các spec test, đánh số theo từng bước của luồng đặt phòng
concept/           Concept dùng chung giữa các spec
  booking_room.cpt     đăng nhập admin, tạo/xoá phòng, tạo booking sẵn, mở form đặt phòng
  booking_date.cpt     chọn ngày nhận / ngày trả ở trang chủ
  booking_guest.cpt    nhập thông tin khách, chuẩn bị dữ liệu đặt phòng
  booking_verify.cpt   toàn bộ các bước kiểm tra kết quả
src/test/java/
  UiStep.java          step thao tác và kiểm tra trên giao diện (Selenium)
  ApiStep.java         step gửi request và kiểm tra response API
  AdminApi.java        đăng nhập và gọi API admin
  CleanupStep.java     step dọn booking/phòng tạo ra trong lúc test
  CommonStep.java      step dùng chung: gán biến, đổi định dạng ngày, chờ
  Store.java           lưu và đọc biến (:SC_, :ENV_, :now_, :random_, :space_ …)
  TableUtil.java       đọc bảng dữ liệu trong .spec và .cpt
  UiScreenshot.java    chụp màn hình trình duyệt đính vào report khi step lỗi
env/default/       Cấu hình môi trường
```
