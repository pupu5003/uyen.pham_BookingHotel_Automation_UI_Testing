# Đặt phòng thành công
tags: ui, booking, guest-info

* gán giá trị "10/03/2027" vào biến ":SC_ci"
* gán giá trị "15/03/2027" vào biến ":SC_co"
* mở form đặt loại phòng "Single" từ ":SC_ci" đến ":SC_co"

## Thông tin khách hợp lệ
Tags: S2, A2

   |Firstname         |Lastname                      |Email               |Phone                |Note                           |
   |------------------|------------------------------|--------------------|---------------------|-------------------------------|
   |Thy               |Nguyen                        |thy.nguyen@gmail.com|09012345678          |Firstname 3 ký tự (ít nhất)    |
   |Phuong Thy        |Nguyen                        |thy.nguyen@gmail.com|09012345678          |Firstname 10 ký tự (ở giữa)    |
   |Phuong Thy Anh Mai|Nguyen                        |thy.nguyen@gmail.com|09012345678          |Firstname 18 ký tự (nhiều nhất)|
   |Thy               |Ngo                           |thy.nguyen@gmail.com|09012345678          |Lastname 3 ký tự (ít nhất)     |
   |Thy               |Nguyen Tran Hoa               |thy.nguyen@gmail.com|09012345678          |Lastname 15 ký tự (ở giữa)     |
   |Thy               |Nguyen Tran Pham Le Hoang Minh|thy.nguyen@gmail.com|09012345678          |Lastname 30 ký tự (nhiều nhất) |
   |Thy               |Nguyen                        |abc@gmail.com       |09012345678          |Email đúng định dạng           |
   |Thy               |Nguyen                        |thy.nguyen@gmail.com|09012345678          |Phone 11 ký tự (ít nhất)       |
   |Thy               |Nguyen                        |thy.nguyen@gmail.com|090123456789012      |Phone 15 ký tự (ở giữa)        |
   |Thy               |Nguyen                        |thy.nguyen@gmail.com|090123456789012345678|Phone 21 ký tự (nhiều nhất)    |

* gán giá trị <Firstname> vào biến ":SC_ten"
* gán giá trị <Lastname> vào biến ":SC_ho"
* nhập thông tin khách tên <Firstname> họ <Lastname> email <Email> số điện thoại <Phone>
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng "1" có booking của khách <Firstname> <Lastname> từ ":SC_ci" đến ":SC_co"

## Khách nhập thông tin bằng nhiều cách
Tags: S3, A2

   |Input Method|
   |------------|
   |Bàn phím    |
   |Copy/paste  |

* gán giá trị "Thy" vào biến ":SC_ten"
* gán giá trị "Nguyen" vào biến ":SC_ho"
* nhập thông tin khách bằng <Input Method>: tên "Thy" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "090123456789"
* kiểm tra form có thông tin khách tên "Thy" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "090123456789"
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng "1" có booking của khách "Thy" "Nguyen" từ ":SC_ci" đến ":SC_co"

## Khách sửa thông tin bị báo lỗi và bấm Reserve Now lại
Tags: S2, A2
* gán giá trị "Thy" vào biến ":SC_ten"
* gán giá trị "Nguyen" vào biến ":SC_ho"
* nhập thông tin khách tên "Ab" họ "Nguyen" email "thy.nguyen@gmail.com" số điện thoại "09012345678"
* bấm button "Reserve Now"
* kiểm tra hiển thị thông báo lỗi "size must be between 3 and 18"
* nhập "Firstname" là "Thy"
* bấm button "Reserve Now"
* kiểm tra hiển thị xác nhận đặt phòng từ ":SC_ci" đến ":SC_co"
* kiểm tra phòng "1" có booking của khách "Thy" "Nguyen" từ ":SC_ci" đến ":SC_co"

___
* dọn dẹp booking phòng "1" ngày nhận ":SC_ci" của khách ":SC_ten" ":SC_ho"
