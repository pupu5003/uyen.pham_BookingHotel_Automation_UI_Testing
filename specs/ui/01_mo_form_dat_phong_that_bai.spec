# Mở form đặt phòng thất bại

tags: ui, booking, open-form, that-bai

* admin tạo phòng loại "Family" giá "100" và lưu mã phòng vào biến ":SC_roomId"
* mở trang đặt phòng ":SC_roomId" từ "10/03/2027" đến "13/03/2027"
* kiểm tra trang đặt phòng hiển thị phòng loại "Family"
* kiểm tra lịch phòng hiển thị "Selected" cho các đêm từ "10/03/2027" đến trước ngày "13/03/2027"

## Mở form đặt phòng thất bại khi admin xoá phòng lúc khách đang xem lịch
Tags: S3, A3
* admin xóa phòng ":SC_roomId"
* bấm button "Reserve Now"
* kiểm tra hiển thị thông báo lỗi phòng không còn tồn tại
* kiểm tra form thông tin khách không được hiển thị
* kiểm tra phòng ":SC_roomId" không có booking nào
___
* dọn dẹp phòng có id ":SC_roomId"
