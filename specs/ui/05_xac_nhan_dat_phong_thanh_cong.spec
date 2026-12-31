# Đặt phòng thành công

tags: ui, booking, confirm

* chuẩn bị cho khách tên "Thy" họ "Nguyen" đặt phòng "1" còn trống từ ngày ":now_[+10+3+2]_[yyyy-MM-dd]" đến ngày ":now_[+12+3+2]_[yyyy-MM-dd]"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"

## Khách nhập đủ thông tin hợp lệ và bấm Reserve Now
Tags: S1, A2
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng ":SC_roomId" có booking của khách ":SC_ten" ":SC_ho" từ ":SC_ci" đến ":SC_co"
* phòng ":SC_roomId" đã kín lịch từ ":SC_ci" đến ":SC_co"

## Khách bấm Reserve Now nhiều lần liên tiếp
Tags: S2, A2
* bấm button "Reserve Now" "3" lần liên tiếp
* chờ "3" giây
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng ":SC_roomId" có booking của khách ":SC_ten" ":SC_ho" từ ":SC_ci" đến ":SC_co"
___
* dọn dẹp booking có id ":SC_bookingId_ui"
