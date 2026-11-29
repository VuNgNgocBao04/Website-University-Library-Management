# Gắn bìa danh mục Huế — 08/10/2026

Đã gắn **19 ảnh bìa** từ gói `bia_sach_dai_hoc_hue.zip` vào 146 đầu sách đã nhập, qua API upload hiện có. API kiểm tra ảnh, lưu PNG với tên an toàn và ghi nhật ký thay đổi bằng tài khoản admin local.

- 19 ảnh có trạng thái nguồn `COVER_SOURCE_MATCH`, liên kết theo source_id và kiểm tra lại ISBN với Book trong database.
- 9 ảnh bìa trải `FULL_WRAP_REVIEW` chưa gắn; cần kiểm tra phần bìa trước.
- 118 bản chưa có ảnh xác nhận trong gói nguồn.
- Các bản chưa có ảnh tiếp tục dùng bìa chữ (tên sách/tác giả) có sẵn trên giao diện. Không phải ảnh bìa xuất bản chính thức.

Đã kiểm tra 19 URL ảnh trả thành công và đúng dữ liệu PNG. Đây là đối chiếu ảnh với hồ sơ nguồn, chưa phải xác nhận ISBN/năm in trực tiếp trên toàn bộ bìa. Giữ cột `edition_verified` trong bảng kết quả để không đánh đồng hai mức xác minh.

Chi tiết đủ 146 dòng: [ket_qua_gan_bia_146.csv](ket_qua_gan_bia_146.csv).

Ảnh nằm trong thư mục uploads cấu hình của backend, bị Git bỏ qua. Bản ghi trước thay đổi được lưu trong `.local/hue-cover-backup-*`. File `giao_trinh_hue_146.sql` xuất ngày 07/10 chưa bao gồm thay đổi bìa; khi chuyển máy cần chuyển cả file ảnh và cập nhật URL tương ứng, không chỉ sao chép SQL cũ.

Chưa thay đổi frontend/backend hoặc tạo cuốn vật lý. Chưa kiểm tra hiển thị bằng trình duyệt trong lần gắn bìa này.
