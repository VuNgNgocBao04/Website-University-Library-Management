# Rà soát bìa toàn database — 08/10/2026

Database có 179 bản ghi Book (bao gồm cả bản đã xóa mềm), không chỉ 146 sách Huế.

- 26 bản có URL ảnh: giữ nguyên. Không khẳng định mọi ảnh mẫu có sẵn là bìa xuất bản đã xác minh.
- 127 bản chưa có ảnh và có ISBN hợp lệ: đã tra từng ISBN qua Open Library API theo lô; không nhận được ảnh bìa cho các ISBN này. Kết quả này chỉ phản ánh nguồn đã tra, không chứng minh không có ảnh ở các nguồn khác.
- 26 bản chưa có ảnh với ISBN mẫu/không hợp lệ: không thể xác minh bìa xuất bản bằng mã đó. Không dùng ảnh của sách cùng tên nhưng khác tác giả.

[Bảng kết quả 179 bản](ra_soat_bia_toan_database.csv) giữ book_id, tên, ISBN và URL nguồn tra cứu. Chưa thay đổi database trong đợt tra này.

Đã xem trực tiếp 9 ảnh bìa trải trong gói Huế: nguồn 5886, 6006, 4565, 5672, 5252, 5408, 5693, 5495 và 5172. Các ảnh có phần bìa trước nhưng chưa tạo file bìa dọc riêng hoặc gắn tự động. Cần xử lý phần bìa trước, kiểm tra nhan đề/tác giả và ISBN/năm của từng bản. Không coi toàn bộ nhóm đã xác minh ấn bản chỉ vì tên sách khớp.

Chưa hoàn thành mục tiêu bìa thật cho mọi sách. Bìa chữ hiện có trong giao diện vẫn là phương án hiển thị cho sách chưa có ảnh; không phải bìa xuất bản chính thức. Không tải toàn văn sách vào repository.
