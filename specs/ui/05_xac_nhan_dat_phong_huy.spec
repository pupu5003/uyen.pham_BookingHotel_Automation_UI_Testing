# Hủy đặt phòng thành công

tags: ui, booking, confirm

* chuẩn bị cho khách tên "Thy" họ "Nguyen" đặt phòng "1" còn trống từ ngày ":now_[+30+3+2]_[yyyy-MM-dd]" đến ngày ":now_[+32+3+2]_[yyyy-MM-dd]"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"

## Khách bấm Cancel trên form
Tags: S3, A3
* bấm button "Cancel"
* form thông tin khách không được hiển thị
* kiểm tra phòng ":SC_roomId" không có booking nào của khách có "lastname" là ":SC_ho"
* phòng ":SC_roomId" còn trống từ ":SC_ci" đến ":SC_co"

___
* dọn dẹp booking của khách có "lastname" là ":SC_ho"
