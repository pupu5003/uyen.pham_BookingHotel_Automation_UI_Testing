# Sau khi khách hủy đặt phòng

tags: ui, booking, after-booking

* chuẩn bị cho khách tên "Thy" họ "Nguyen" đặt phòng "1" còn trống từ ngày ":now_[+30+4+2]_[yyyy-MM-dd]" đến ngày ":now_[+33+4+2]_[yyyy-MM-dd]"

## Lịch phòng giữ nguyên
Tags: S3, A3
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Cancel"
* mở trang đặt phòng ":SC_roomId" từ ":SC_ci" đến ":SC_co"
* kiểm tra lịch phòng không hiển thị Unavailable cho các đêm từ ":SC_ci" đến ":SC_co"

___
* dọn dẹp booking phòng ":SC_roomId" ngày nhận ":SC_ci" của khách ":SC_ten" ":SC_ho"
