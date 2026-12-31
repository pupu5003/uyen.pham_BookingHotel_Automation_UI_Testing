# Thông tin giá tiền hiển thị đúng

tags: ui, booking, price

Setup mỗi scenario: khách chọn ngày ở trang chủ, chọn phòng rồi bấm Reserve Now để mở form đặt phòng.
Price = giá một đêm. Room Total = Price x Nights. Total = Room Total + phí dọn phòng £25 + phí dịch vụ £15.

## Khách chọn các loại phòng khác nhau
Tags: S2, A2

   |Room Type|Price|Room Total|Total|
   |---------|-----|----------|-----|
   |Single   |100  |500       |540  |
   |Double   |150  |750       |790  |
   |Suite    |225  |1125      |1165 |

* chọn ngày nhận ":now_[+60+0+0]_[dd/MM/yyyy]", ngày trả ":now_[+65+0+0]_[dd/MM/yyyy]" ở trang chủ, chọn phòng <Room Type> rồi bấm Reserve Now
* kiểm tra hiển thị thông tin giá tiền: giá <Price> mỗi đêm, "5" đêm là <Room Total>, tổng tiền <Total>

## Khách chọn số đêm lưu trú khác nhau
Tags: S2, A2

   |Check Out                  |Nights|Room Total|Total|Note                |
   |---------------------------|------|----------|-----|--------------------|
   |:now_[+61+0+0]_[dd/MM/yyyy]|1     |100       |140  |Ít nhất 1 đêm       |
   |:now_[+65+0+0]_[dd/MM/yyyy]|5     |500       |540  |Nhiều đêm           |
   |:now_[+90+0+0]_[dd/MM/yyyy]|30    |3000      |3040 |Lưu trú dài (30 đêm)|

* chọn ngày nhận ":now_[+60+0+0]_[dd/MM/yyyy]", ngày trả <Check Out> ở trang chủ, chọn phòng "Single" rồi bấm Reserve Now
* kiểm tra hiển thị thông tin giá tiền: giá "100" mỗi đêm, <Nights> đêm là <Room Total>, tổng tiền <Total>
