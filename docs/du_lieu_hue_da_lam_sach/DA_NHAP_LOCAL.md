# Đã nhập danh mục vào MySQL local — 07/10/2026

Đã nhập **146 đầu sách** từ `danh_muc_chuan_bi_nhap.csv` vào database `library` của instance dự án ở `127.0.0.1:3307`.

- 146 ISBN chưa có trước lần nhập; đã kiểm tra đủ 146 Book sau khi commit.
- Tạo các thể loại còn thiếu theo tên; giữ toàn bộ tác giả trong mô tả.
- Đối chiếu dữ liệu trước–sau: sách cũ, tài khoản, cuốn vật lý, phiếu/chi tiết mượn, vi phạm và thanh toán không đổi.
- Không tạo BookItem: chưa có số lượng/vị trí sách thực tế. Đầu sách mới chưa có cuốn khả dụng để mượn.
- Chưa gắn ảnh bìa trong lần nhập này.

Bản sao lưu toàn database trước nhập và ánh xạ source_id → Book.id nằm trong `.local/hue-import-20261007T123652Z/`, không đưa lên Git. Database không tự đồng bộ khi push repository.

Máy local khác đã khởi tạo schema có thể xem trước và nhập bằng:

```powershell
python scripts/import-hue-local.py
python scripts/import-hue-local.py --apply
```

Script chỉ chấp nhận instance có datadir `.local/mysql` của dự án, dùng MySQL CLI theo đường dẫn trong script. Mặc định chỉ xem trước. Khi áp dụng, bắt buộc sao lưu thành công trước một transaction. ISBN đã có cùng tên và chưa xóa mềm được bỏ qua; khác tên hoặc đã xóa mềm thì dừng để xử lý. Script không dùng cho server production.

Các báo cáo rà soát trước đây mô tả chất lượng dữ liệu, không phải nhật ký trạng thái database. Kết quả lần này được kiểm tra trực tiếp bằng MySQL; chưa kiểm tra lại giao diện/API vì backend chưa chạy tại thời điểm nhập.
