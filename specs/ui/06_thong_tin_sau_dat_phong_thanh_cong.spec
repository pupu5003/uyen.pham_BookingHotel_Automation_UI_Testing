# Sau khi khách đặt phòng thành công

tags: ui, booking, after-booking

* chuẩn bị cho khách tên "Thy" họ "Nguyen" đặt phòng "1" còn trống từ ngày ":now_[+10+4+2]_[yyyy-MM-dd]" đến ngày ":now_[+13+4+2]_[yyyy-MM-dd]"

## Booking Confirmed hiển thị đúng thời gian lưu trú
Tags: S3, A2
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng ":SC_roomId" có booking của khách ":SC_ten" ":SC_ho" từ ":SC_ci" đến ":SC_co"

## Lịch phòng hiển thị thêm các đêm Unavailable
Tags: S3, A3
* mở trang đặt phòng ":SC_roomId" từ ":SC_ci" đến ":SC_co"
* kiểm tra lịch phòng không hiển thị Unavailable cho các đêm từ ":SC_ci" đến ":SC_co"
* bấm button "Reserve Now"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng ":SC_roomId" có booking của khách ":SC_ten" ":SC_ho" từ ":SC_ci" đến ":SC_co"
* mở trang đặt phòng ":SC_roomId" từ ":SC_ci" đến ":SC_co"
* kiểm tra lịch phòng hiển thị Unavailable cho các đêm từ ":SC_ci" đến ":SC_co"

___
* dọn dẹp booking có id ":SC_bookingId_ui"
