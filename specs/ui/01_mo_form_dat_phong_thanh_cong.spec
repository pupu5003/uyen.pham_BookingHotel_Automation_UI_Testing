# Mở form đặt phòng thành công

tags: ui, booking, open-form, thanh-cong

   |Room Type|Check In                   |Check Out                  |Note             |
   |---------|---------------------------|---------------------------|-----------------|
   |Single   |:now_[+60+0+0]_[dd/MM/yyyy]|:now_[+63+0+0]_[dd/MM/yyyy]|Chọn cả hai ngày |
   |Double   |[mặc định]                 |[mặc định]                 |Không đổi ngày   |
   |Suite    |[mặc định]                 |:now_[+3+0+0]_[dd/MM/yyyy] |Chỉ chọn Ngày trả|

[mặc định] = không đổi ô ngày ở trang chủ: Ngày nhận mặc định là hôm nay, Ngày trả mặc định là ngày mai.
Thông tin giá tiền được kiểm tra ở spec riêng: 02_thong_tin_gia_tien.spec.

* chọn ngày nhận <Check In> và ngày trả <Check Out> ở trang chủ
* bấm button "Book now" ở phòng <Room Type>

## Mở form đặt phòng thành công khi phòng tồn tại và khách đã chọn Ngày nhận, Ngày trả
tags: S1, A2

* trang đặt phòng hiển thị phòng loại <Room Type>
* kiểm tra lịch phòng hiển thị "Selected" cho các đêm từ <Check In> đến ngày <Check Out>
* bấm button "Reserve Now"
* kiểm tra form thông tin khách hàng hiển thị các ô "Firstname", "Lastname", "Email", "Phone"
