# Khi khách đặt phòng thất bại

tags: ui, booking, after-booking

* chuẩn bị cho khách tên "Thy" họ "Nguyen" đặt phòng "1" còn trống từ ngày ":now_[+20+4+2]_[yyyy-MM-dd]" đến ngày ":now_[+23+4+2]_[yyyy-MM-dd]"

## Lịch phòng giữ nguyên
Tags: S3, A3
Booking của Minh: ngày +20 → +22 (đêm 20, 21). Thy đặt ngày +21 → +24, trùng đêm 21 nên bị từ chối.

Precondition:
* gán giá trị ":now_[+22+4+2]_[yyyy-MM-dd]" vào biến ":SC_minh_tra"
* gán giá trị ":now_[+21+4+2]_[yyyy-MM-dd]" vào biến ":SC_thy_nhan"
* gán giá trị ":now_[+24+4+2]_[yyyy-MM-dd]" vào biến ":SC_thy_tra"
* tạo booking sẵn của khách Minh Nguyen cho phòng ":SC_roomId" từ ":SC_ci" đến ":SC_minh_tra"

Test Step
* mở trang đặt phòng ":SC_roomId" từ ":SC_thy_nhan" đến ":SC_thy_tra"
* kiểm tra lịch phòng hiển thị Unavailable cho các đêm từ ":SC_ci" đến ":SC_minh_tra"
* kiểm tra lịch phòng không hiển thị Unavailable cho các đêm từ ":SC_minh_tra" đến ":SC_thy_tra"
* bấm button "Reserve Now"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra không hiển thị xác nhận đặt phòng
* mở trang đặt phòng ":SC_roomId" từ ":SC_thy_nhan" đến ":SC_thy_tra"
* kiểm tra lịch phòng hiển thị Unavailable cho các đêm từ ":SC_ci" đến ":SC_minh_tra"
* kiểm tra lịch phòng không hiển thị Unavailable cho các đêm từ ":SC_minh_tra" đến ":SC_thy_tra"

## Form giữ nguyên thông tin khách đã nhập khi thông tin không hợp lệ
Tags: S3, A3
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "abc" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra hiển thị thông báo lỗi "must be a well-formed email address"
* kiểm tra form có thông tin khách tên ":SC_ten" họ ":SC_ho" email "abc" số điện thoại "09012345678"

## Form giữ nguyên thông tin khách đã nhập khi trùng lịch booking hiện có
Tags: S3, A3
* tạo booking sẵn của khách Minh Nguyen cho phòng ":SC_roomId" từ ":SC_ci" đến ":SC_co"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra không hiển thị xác nhận đặt phòng
* kiểm tra form có thông tin khách tên ":SC_ten" họ ":SC_ho" email "thy.nguyen@gmail.com" số điện thoại "09012345678"

___
* dọn dẹp booking có id ":SC_bookingId"
* dọn dẹp booking phòng ":SC_roomId" ngày nhận ":SC_ci" của khách ":SC_ten" ":SC_ho"
* dọn dẹp booking phòng ":SC_roomId" ngày nhận ":SC_thy_nhan" của khách ":SC_ten" ":SC_ho"
