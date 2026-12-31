# Đặt phòng thành công

tags: ui, booking, stay-dates

   |checkin                    |checkout                   |note                                       |
   |---------------------------|---------------------------|-------------------------------------------|
   |:now_[+3+2+2]_[yyyy-MM-dd] |:now_[+5+2+2]_[yyyy-MM-dd] |Khoảng ngày chưa có booking nào            |
   |:now_[+6+2+2]_[yyyy-MM-dd] |:now_[+9+2+2]_[yyyy-MM-dd] |Kết thúc trước booking hiện có             |
   |:now_[+15+2+2]_[yyyy-MM-dd]|:now_[+17+2+2]_[yyyy-MM-dd]|Bắt đầu sau booking hiện có                |
   |:now_[+7+2+2]_[yyyy-MM-dd] |:now_[+10+2+2]_[yyyy-MM-dd]|Ngày trả bằng Ngày nhận của booking hiện có|
   |:now_[+14+2+2]_[yyyy-MM-dd]|:now_[+16+2+2]_[yyyy-MM-dd]|Ngày nhận bằng Ngày trả của booking hiện có|

* gán giá trị "1" vào biến ":SC_roomId"
* gán giá trị <checkin> vào biến ":SC_ci"
* gán giá trị <checkout> vào biến ":SC_co"
* tạo booking sẵn của khách Minh Nguyen cho phòng ":SC_roomId" từ ":now_[+10+2+2]_[yyyy-MM-dd]" đến ":now_[+14+2+2]_[yyyy-MM-dd]"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"

## Phòng còn trống trong thời gian lưu trú đã chọn
Tags: S2, A2

* nhập thông tin khách tên "Thy" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng ":SC_roomId" có booking của khách "Thy" "Nguyen" từ ":SC_ci" đến ":SC_co"
___
* dọn dẹp booking có id ":SC_bookingId_ui"
* dọn dẹp booking có id ":SC_bookingId"
