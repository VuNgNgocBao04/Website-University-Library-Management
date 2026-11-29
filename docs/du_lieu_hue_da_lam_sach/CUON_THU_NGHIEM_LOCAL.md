# Cuốn thử nghiệm cho danh mục Huế — 19/10/2026

Đã thêm **146 BookItem**, mỗi đầu sách Huế một cuốn, để thử nghiệp vụ mượn–trả local.

- Barcode: `HUE-LOCAL-<source_id>-001`, riêng từng cuốn, không dùng ISBN làm barcode.
- Vị trí: `Khu thu nghiem local - Hue`.
- Tình trạng `GOOD`, trạng thái `AVAILABLE` khi tạo.
- Đây là số lượng giả lập phục vụ đồ án, không xác nhận thư viện có sách vật lý.
- Giữ nguyên 49 cuốn cũ, sách, tài khoản và giao dịch đã có.
- Sao lưu trước khi thêm tại `.local/hue-item-seed-20261019T095948Z/library-before.sql`.

Công cụ chỉ hoạt động trên MySQL local có datadir đúng `.local/mysql` của dự án. Mặc định chỉ xem trước; `--apply` mới ghi. Nếu đầu sách đã có cuốn thì giữ nguyên, không tạo thêm hoặc đặt lại trạng thái cuốn đang mượn. Lần xem trước sau khi thêm báo 0 cuốn cần tạo.

```powershell
python scripts/seed-hue-items-local.py
python scripts/seed-hue-items-local.py --apply
```

Kết quả kiểm tra database: `KET_QUA_THEM_CUON_LOCAL.json`. File SQL 146 đầu sách đã xuất trước đây không bao gồm cuốn thử nghiệm mới. Sau khi nhập file SQL đó trên môi trường local khác, dùng công cụ trên nếu muốn có dữ liệu thử mượn–trả.

Để thử nghiệp vụ: đăng nhập librarian → lập phiếu cho tài khoản student → dùng barcode từ danh sách cuốn của một sách Huế → trả cuốn đó. Giao dịch thử tạo trên web sẽ được lưu vào lịch sử. Không xóa lịch sử cũ để chuẩn bị demo.

Kiểm chứng qua API ngày 19/10/2026: đăng nhập thủ thư thành công; tra cứu đủ 146 mã vạch ở trạng thái AVAILABLE; bộ lọc sách khả dụng trả đủ 146 đầu sách Huế. Chưa chạy giao dịch mượn–trả mới trong bước này. Backend đã khởi động thành công sau khi biên dịch sạch bằng Maven để loại bỏ class lỗi trong target.
