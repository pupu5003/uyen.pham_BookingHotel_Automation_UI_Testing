# Đặt phòng thất bại

tags: ui, booking, confirm

* chuẩn bị cho khách tên "Thy" họ "Nguyen" đặt phòng "1" còn trống từ ngày ":now_[+20+3+2]_[yyyy-MM-dd]" đến ngày ":now_[+22+3+2]_[yyyy-MM-dd]"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"

## Khách bị mất mạng lúc bấm Reserve Now
Tags: S3, A2
* ngắt kết nối mạng
* bấm button "Reserve Now"
* chờ "3" giây
* khôi phục kết nối mạng
* kiểm tra không hiển thị xác nhận đặt phòng
* kiểm tra phòng ":SC_roomId" không có booking của khách ":SC_ten" ":SC_ho" ngày nhận ":SC_ci"
* phòng ":SC_roomId" còn trống từ ":SC_ci" đến ":SC_co"
* hiển thị thông báo lỗi cho khách
___
* dọn dẹp booking phòng ":SC_roomId" ngày nhận ":SC_ci" của khách ":SC_ten" ":SC_ho"
