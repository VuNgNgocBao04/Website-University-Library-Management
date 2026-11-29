# Chuẩn bị dữ liệu nhập ứng dụng

Có **146 đầu sách** trong `danh_muc_chuan_bi_nhap.csv`: 139 bản READY và 7 bản chỉ vướng độ dài tác giả.

Nhóm điều chỉnh cách hiển thị tác giả: 6024, 5956, 5591, 5461, 5389, 5144, 4865. Cột `author` hiển thị người đầu tiên theo thứ tự nguồn và “các tác giả khác”; không gán người đó là chủ biên nếu nguồn không ghi. Toàn bộ tên được giữ nguyên trong `full_author` và `description`. Khi nhập, bắt buộc ghi `description` để không mất danh sách tác giả. Dữ liệu rà soát gốc không bị rút ngắn hoặc đổi trạng thái.

File này là dữ liệu chuẩn bị, chưa phải request JSON trực tiếp: cần ánh xạ `category` sang categoryId của database đích. Chưa nhập MySQL, chưa tạo barcode/BookItem và chưa xác nhận thư viện sở hữu bản in. Không dùng ISBN làm barcode.

Các bản thiếu/sai ISBN, thiếu tác giả, xung đột ấn bản hoặc chỉ có bản điện tử vẫn nằm ngoài file này. Không điền ISBN giả hoặc mã nội bộ vào cột ISBN.

## Kiểm soát trước khi nhập database

- `quyet_dinh_nhap_240.csv`: quyết định cho đủ 240 dòng, giữ source_id, liên kết trùng và nguồn bằng chứng.
- `tam_hoan_nhap.csv`: 61 dòng chưa nhập, kèm việc cần làm cụ thể cho từng dòng. Không coi các lỗi này đã được xác minh xong.
- Bản trùng đã xác nhận không được tạo Book riêng. Khi lưu quan hệ nguồn, trỏ về `duplicate_of`; nếu bản đại diện còn vướng thì cả nhóm vẫn chờ.
- Bản nghi trùng chưa được tự gộp, nhất là khác năm hoặc số tập. Toàn bộ nhóm có xung đột ISBN bị giữ ngoài danh sách nhập.
- Thiếu tác giả không được thay bằng tên ngẫu nhiên hoặc tên trường. Cần chứng cứ đúng sách trước khi đưa vào danh mục sử dụng.
- Khi nhập thật, kiểm tra ISBN đã có ở database đích và lưu ánh xạ source_id → Book.id để chạy lại không nhân bản sách. Không ghi đè sách hoặc giao dịch đang tồn tại chỉ vì tên tương tự.
- Tạo Category trước rồi ánh xạ categoryId; nhập Book trong transaction. BookItem chỉ được tạo theo số cuốn thực tế đã tiếp nhận.

Ứng dụng hiện vẫn yêu cầu ISBN; file này tương thích yêu cầu đó. Chưa thực hiện migration hoặc thay đổi API cho ISBN nullable.

Tạo lại sau mỗi lần cập nhật bộ CSV:

```powershell
python scripts/prepare-hue-import.py
```

Đã kiểm tra tính duy nhất source_id/ISBN, checksum ISBN, giới hạn tên hiển thị và danh sách tác giả đầy đủ trong mô tả.
