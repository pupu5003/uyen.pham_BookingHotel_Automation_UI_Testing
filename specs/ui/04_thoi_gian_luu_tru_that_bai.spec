# Đặt phòng thất bại

tags: ui, booking, stay-dates

* gán giá trị "1" vào biến ":SC_roomId"

## Thời gian lưu trú đã chọn không hợp lệ
Tags: S2, A2

   |checkin                    |checkout                   |note                    |
   |---------------------------|---------------------------|------------------------|
   |:now_[+22+2+2]_[yyyy-MM-dd]|:now_[+20+2+2]_[yyyy-MM-dd]|Ngày trả trước Ngày nhận|
   |:now_[+22+2+2]_[yyyy-MM-dd]|:now_[+22+2+2]_[yyyy-MM-dd]|Ngày trả bằng Ngày nhận |

* gán giá trị <checkin> vào biến ":SC_ci"
* gán giá trị <checkout> vào biến ":SC_co"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên "Thy" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "090123456789"
* bấm button "Reserve Now"
* kiểm tra đặt phòng ":SC_roomId" bị từ chối cho khách "Thy" "Nguyen" ngày nhận ":SC_ci"

## Thời gian lưu trú trùng lịch booking hiện có
Tags: S2, A2

   |checkin                    |checkout                   |note      |
   |---------------------------|---------------------------|----------|
   |:now_[+10+2+2]_[yyyy-MM-dd]|:now_[+14+2+2]_[yyyy-MM-dd]|Trùng khớp|
   |:now_[+11+2+2]_[yyyy-MM-dd]|:now_[+13+2+2]_[yyyy-MM-dd]|Nằm trong |
   |:now_[+9+2+2]_[yyyy-MM-dd] |:now_[+15+2+2]_[yyyy-MM-dd]|Bao trùm  |
   |:now_[+8+2+2]_[yyyy-MM-dd] |:now_[+11+2+2]_[yyyy-MM-dd]|Giao đầu  |
   |:now_[+12+2+2]_[yyyy-MM-dd]|:now_[+16+2+2]_[yyyy-MM-dd]|Giao cuối |

* gán giá trị <checkin> vào biến ":SC_ci"
* gán giá trị <checkout> vào biến ":SC_co"
* tạo booking sẵn của khách Minh Nguyen cho phòng ":SC_roomId" từ ":now_[+10+2+2]_[yyyy-MM-dd]" đến ":now_[+14+2+2]_[yyyy-MM-dd]"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên "Thy" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra đặt phòng ":SC_roomId" bị từ chối cho khách "Thy" "Nguyen" ngày nhận ":SC_ci" và lịch phòng chỉ có khoảng từ ":now_[+10+2+2]_[yyyy-MM-dd]" đến ":now_[+14+2+2]_[yyyy-MM-dd]"

## Khách khác đã đặt cùng phòng, trùng ngày trước lúc khách bấm Reserve Now
Tags: S2, A2
* gán giá trị ":now_[+25+2+2]_[yyyy-MM-dd]" vào biến ":SC_ci"
* gán giá trị ":now_[+27+2+2]_[yyyy-MM-dd]" vào biến ":SC_co"
* mở form đặt phòng ":SC_roomId" từ ngày ":SC_ci" đến ngày ":SC_co"
* nhập thông tin khách tên "Thy" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* tạo booking sẵn của khách Minh Nguyen cho phòng ":SC_roomId" từ ":SC_ci" đến ":SC_co"
* bấm button "Reserve Now"
* kiểm tra đặt phòng ":SC_roomId" bị từ chối cho khách "Thy" "Nguyen" ngày nhận ":SC_ci"

___
* dọn dẹp booking có id ":SC_bookingId"
* dọn dẹp booking phòng ":SC_roomId" ngày nhận ":SC_ci" của khách "Thy" "Nguyen"
