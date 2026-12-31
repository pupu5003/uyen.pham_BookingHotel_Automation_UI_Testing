# BookingHotel – Automation UI Testing

Bộ test tự động giao diện cho luồng **đặt phòng** của trang [automationintesting.online](https://automationintesting.online) (Shady Meadows B&B), viết bằng **Gauge + Java + Selenium**.

Phạm vi: mở form đặt phòng, thông tin giá tiền, thông tin khách, thời gian lưu trú, xác nhận đặt phòng và thông tin sau khi đặt phòng.

## Tóm tắt kết quả

> Lần chạy gần nhất: **31/12/2026 11:56** · môi trường `default` · tổng thời gian **9 phút 01 giây**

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

Yêu cầu:
- Java 17 trở lên
- Maven
- [Gauge](https://gauge.org) kèm plugin `java` và `html-report`
- Google Chrome

Tạo file tài khoản admin. Các bước chuẩn bị và dọn dữ liệu test sẽ đăng nhập bằng tài khoản này:

```bash
cp env/default/admin.properties.example env/default/admin.properties
# rồi điền admin_username và admin_password
```

`admin.properties` đã nằm trong `.gitignore` nên không bị đưa lên git.

Các cấu hình khác nằm trong `env/default/booking.properties`: `base_url`, `headless`, `explicit_wait`.

## Cách chạy

```bash
# Chạy toàn bộ
mvn test

# Chạy một spec
gauge run specs/ui/02_thong_tin_gia_tien.spec

# Chạy một scenario (thêm số dòng của tiêu đề "##")
gauge run specs/ui/01_mo_form_dat_phong_thanh_cong.spec:17

# Chạy lại các scenario vừa lỗi
gauge run --failed
```

Report HTML được tạo tại `reports/html-report/index.html`. Thư mục `reports/` không được đưa lên git.

## Cấu trúc thư mục

```
specs/ui/          Các spec test, đánh số theo từng bước của luồng đặt phòng
concept/           Concept dùng chung
  booking_room.cpt     đăng nhập admin, tạo/xoá phòng, tạo booking sẵn, mở form đặt phòng
  booking_date.cpt     chọn ngày nhận / ngày trả ở trang chủ
  booking_guest.cpt    nhập thông tin khách, chuẩn bị dữ liệu đặt phòng
  booking_verify.cpt   toàn bộ các bước kiểm tra
src/test/java/     Step implementation (UI bằng Selenium, API bằng HttpClient, dọn dữ liệu)
env/default/       Cấu hình môi trường
```
