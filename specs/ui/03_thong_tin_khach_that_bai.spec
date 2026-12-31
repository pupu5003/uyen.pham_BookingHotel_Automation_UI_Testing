# Đặt phòng thất bại
tags: ui, booking, guest-info

* gán giá trị "10/03/2027" vào biến ":SC_ci"
* gán giá trị "15/03/2027" vào biến ":SC_co"
* mở form đặt loại phòng "Double" từ ":SC_ci" đến ":SC_co"

## Thông tin khách không hợp lệ
Tags: S3, A2
   |Firstname          |Lastname                       |Email               |Phone                 |Message                                                                                                                                                                                           |Note                                |
   |-------------------|-------------------------------|--------------------|----------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------|
   |                   |Nguyen                         |thy.nguyen@gmail.com|09012345678           |Firstname should not be blank, size must be between 3 and 18                                                                                                                                   |Firstname để trống                  |
   |:space_[3]         |Nguyen                         |thy.nguyen@gmail.com|09012345678           |Firstname should not be blank                                                                                                                                                                  |Firstname chỉ có khoảng trắng       |
   |Ab                 |Nguyen                         |thy.nguyen@gmail.com|09012345678           |size must be between 3 and 18                                                                                                                                                                  |Firstname 2 ký tự (ít hơn 3)        |
   |Abcdefghijklmnopqrs|Nguyen                         |thy.nguyen@gmail.com|09012345678           |size must be between 3 and 18                                                                                                                                                                  |Firstname 19 ký tự (nhiều hơn 18)   |
   |Thy                |                               |thy.nguyen@gmail.com|09012345678           |Lastname should not be blank, size must be between 3 and 30                                                                                                                                    |Lastname để trống                   |
   |Thy                |:space_[3]                     |thy.nguyen@gmail.com|09012345678           |Lastname should not be blank                                                                                                                                                                   |Lastname chỉ có khoảng trắng        |
   |Thy                |Ab                             |thy.nguyen@gmail.com|09012345678           |size must be between 3 and 30                                                                                                                                                                  |Lastname 2 ký tự (ít hơn 3)         |
   |Thy                |Abcdefghijklmnopqrstuvwxyzabcde|thy.nguyen@gmail.com|09012345678           |size must be between 3 and 30                                                                                                                                                                  |Lastname 31 ký tự (nhiều hơn 30)    |
   |Thy                |Nguyen                         |                    |09012345678           |must not be empty                                                                                                                                                                              |Email để trống                      |
   |Thy                |Nguyen                         |abc                 |09012345678           |must be a well-formed email address                                                                                                                                                            |Email thiếu @                       |
   |Thy                |Nguyen                         |@gmail.com          |09012345678           |must be a well-formed email address                                                                                                                                                            |Email thiếu phần trước @            |
   |Thy                |Nguyen                         |abc@                |09012345678           |must be a well-formed email address                                                                                                                                                            |Email thiếu tên miền                |
   |Thy                |Nguyen                         |@                   |09012345678           |must be a well-formed email address                                                                                                                                                            |Email thiếu phần trước @ và tên miền|
   |Thy                |Nguyen                         |abc@@gmail.com      |09012345678           |must be a well-formed email address                                                                                                                                                            |Email nhiều hơn một @               |
   |Thy                |Nguyen                         |thy.nguyen@gmail.com|                      |must not be empty, size must be between 11 and 21                                                                                                                                              |Phone để trống                      |
   |Thy                |Nguyen                         |thy.nguyen@gmail.com|0901234567            |size must be between 11 and 21                                                                                                                                                                 |Phone 10 ký tự (ít hơn 11)          |
   |Thy                |Nguyen                         |thy.nguyen@gmail.com|0901234567890123456789|size must be between 11 and 21                                                                                                                                                                 |Phone 22 ký tự (nhiều hơn 21)       |
   |                   |                               |                    |                      |Firstname should not be blank, Lastname should not be blank, must not be empty, must not be empty, size must be between 3 and 18, size must be between 3 and 30, size must be between 11 and 21|Tất cả thông tin khách để trống     |

* gán giá trị <Firstname> vào biến ":SC_ten"
* gán giá trị <Lastname> vào biến ":SC_ho"
* nhập thông tin khách tên <Firstname> họ <Lastname> email <Email> số điện thoại <Phone>
* bấm button "Reserve Now"
* kiểm tra hiển thị thông báo lỗi <Message>
* kiểm tra không hiển thị xác nhận đặt phòng
* kiểm tra phòng "2" không có booking của khách <Firstname> <Lastname> ngày nhận ":SC_ci"

___
* dọn dẹp booking phòng "2" ngày nhận ":SC_ci" của khách ":SC_ten" ":SC_ho"
