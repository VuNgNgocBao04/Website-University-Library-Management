# UniLib — Giới thiệu, chức năng và hướng dẫn kiểm thử

## 1. Giới thiệu

UniLib là website quản lý thư viện trường đại học. Ứng dụng hỗ trợ tra cứu đầu sách, quản lý cuốn sách vật lý, tài khoản bạn đọc, quy định mượn, giao dịch mượn/trả, vi phạm, khoản phí, thông báo và báo cáo. Giao diện React gọi REST API chạy bằng Java/Spring Boot; dữ liệu lưu trong MySQL.

Đây là ứng dụng đồ án có môi trường local để trình diễn. Dữ liệu seed và phí trong môi trường này chỉ phục vụ thử nghiệm, không phản ánh nghiệp vụ hay tồn kho thực tế.

## 2. Vai trò và quyền hạn

| Vai trò | Có thể sử dụng | Không được phép |
| --- | --- | --- |
| ADMIN — Quản trị | Dashboard; quản lý tài khoản và trạng thái; phân vai trò; quy định mượn; danh mục sách, thể loại, cuốn sách; xem vi phạm; báo cáo và xuất CSV/PDF; hồ sơ cá nhân | Không lập phiếu, nhận trả, báo mất hoặc thu tiền |
| LIBRARIAN — Thủ thư | Dashboard; quản lý sách, thể loại và cuốn; duyệt/từ chối yêu cầu mượn online, xác nhận giao sách tại quầy; lập phiếu, nhận trả, theo dõi quá hạn; ghi nhận mất sách; xử lý vi phạm, thu phí; hồ sơ cá nhân | Không quản lý tài khoản/quy định hoặc xem báo cáo quản trị |
| READER — Bạn đọc | Tra cứu danh mục; gửi và theo dõi yêu cầu mượn online; xem chi tiết sách và cuốn còn; xem sách đang mượn, lịch sử, thông báo; cập nhật hồ sơ/đổi mật khẩu; yêu cầu đặt lại mật khẩu | Không tự xác nhận đã nhận sách/trả sách; không xem dữ liệu người khác hoặc thao tác quản lý |

Quyền được kiểm tra ở cả giao diện và API. ADMIN không có quyền giao dịch thủ thư; Reader chỉ xem dữ liệu của chính mình.

## 3. Chức năng chính

### Trang giới thiệu và tra cứu

- Trang `/home` giới thiệu thư viện và cho phép nhập từ khóa tìm sách.
- Danh mục tại `/` hỗ trợ tìm theo tên sách, tác giả hoặc ISBN, lọc theo thể loại, nhà xuất bản, năm và tình trạng sẵn có.
- Trang chi tiết hiển thị thông tin sách cùng các cuốn vật lý, mã vạch, vị trí và tình trạng.
- Bạn đọc có thể đăng ký mượn đầu sách còn cuốn sẵn có. Hệ thống giữ một cuốn, chờ thủ thư duyệt; bạn đọc có thể hủy yêu cầu đang chờ hoặc đã duyệt.
- Thủ thư duyệt/từ chối tại mục Mượn & trả. Sau khi duyệt, bạn đọc có 48 giờ đến quầy nhận sách; quá hạn, yêu cầu tự hết hiệu lực và cuốn được giải phóng. Thủ thư xác nhận giao sách tại quầy; lúc đó phiếu mượn chính thức mới được tạo và tính hạn trả.
- Chỉ người đã đăng nhập mới xem danh mục và dữ liệu thư viện.

### Tài khoản và bảo mật

- Đăng nhập/đăng xuất bằng session cookie HttpOnly và CSRF token.
- Hồ sơ cá nhân, đổi mật khẩu, quên mật khẩu và đặt lại bằng liên kết gửi qua SMTP.
- ADMIN tạo, sửa, khóa/mở tài khoản và đổi vai trò. Thay đổi vai trò làm phiên cũ hết hiệu lực.
- Tài khoản local seed ban đầu: `admin`, `librarian`, `student`, `lecturer`. Cả bốn dùng mật khẩu trong `.local/env.ps1` ở biến `DEMO_PASSWORD`.
- Seed chỉ tạo tài khoản khi bảng users còn trống. Nếu database đã có dữ liệu, mật khẩu trong file cấu hình không tự thay đổi mật khẩu đã lưu.

### Danh mục và cuốn sách

- ADMIN/Thủ thư thêm, sửa và xóa mềm đầu sách; tạo/sửa thể loại; thêm nhiều mã vạch; cập nhật vị trí và tình trạng cuốn.
- Hỗ trợ tải ảnh bìa PNG/JPEG tối đa 5 MB; API giới hạn ảnh 20 triệu pixel.
- Có nhật ký thay đổi đầu sách. Không xóa thể loại đang được sách sử dụng.
- Tình trạng cuốn gồm khả dụng, đang mượn, hư hỏng, đã mất và đã thanh lý/rút khỏi lưu thông.

### Mượn, trả và quá hạn

- Chỉ Thủ thư lập phiếu, chọn bạn đọc và mã vạch đang khả dụng; hệ thống kiểm tra hạn mức và quy định mượn.
- Thủ thư nhận trả từng cuốn, ghi nhận tình trạng tốt hoặc hư hỏng. Trả sách hư cần lý do và phí.
- Hệ thống tính ngày trễ và phí theo quy định đã chụp tại thời điểm lập phiếu. Đổi quy định không làm thay đổi phiếu cũ.
- Có màn hình phiếu mượn, các cuốn quá hạn và trạng thái trả một phần/đã đóng.

### Vi phạm, mất sách và thu phí

- Thủ thư ghi nhận sách mất cùng phí/lý do và có thao tác đóng nghĩa vụ mượn mất với căn cứ.
- Khoản phí và trạng thái xử lý vi phạm được theo dõi riêng. Có thể thu nhiều lần, xem sổ thu, không cho thu vượt số còn nợ.
- Phí quá hạn được hệ thống tính khi xử lý trả/đóng nghĩa vụ; phí hư hỏng được ghi nhận khi nhận trả.

### Thông báo và báo cáo

- Bạn đọc xem thông báo, đánh dấu đã đọc từng thông báo hoặc tất cả.
- ADMIN xem báo cáo theo khoảng ngày, gồm phiếu mượn, lượt cuốn, sách phổ biến, quá hạn, phí phát sinh, tiền đã thu và tổng nợ; có thể tải CSV/PDF.
- Ngày kết thúc trên bộ lọc báo cáo được tính trọn ngày theo giờ Việt Nam.

### Giới hạn hiện tại

- Pre-Order chỉ là trang giới thiệu tính năng dự kiến; chưa có đặt trước, giỏ hàng hoặc API.
- Bạn đọc không tự đặt mượn trực tuyến; giao dịch do Thủ thư thực hiện.
- Mailpit dùng làm hộp thư thử nghiệm local; không phải SMTP gửi thư production.

## 4. Chuẩn bị và khởi chạy local

Thực hiện từ thư mục gốc dự án bằng PowerShell. Cần JDK 25, Node.js 22.12+, MySQL 8.0; script cài Maven/Mailpit được mô tả trong README. Môi trường local mặc định dùng MySQL `127.0.0.1:3307`, backend `127.0.0.1:18081`, Vite `127.0.0.1:5173`, Mailpit `127.0.0.1:8025` (SMTP `1025`).

```powershell
# Chạy một lần nếu Maven chưa được chuẩn bị
powershell -ExecutionPolicy Bypass -File scripts/setup-tools.ps1

# Khởi tạo/khởi động MySQL local và tạo .local/env.ps1 nếu chưa có
powershell -ExecutionPolicy Bypass -File scripts/start-mysql.ps1

# Khởi động hộp thư thử nghiệm
powershell -ExecutionPolicy Bypass -File scripts/setup-mailpit.ps1
```

Mở terminal thứ nhất ở thư mục gốc để giữ backend chạy:

```powershell
$env:PORT = '18081'
powershell -ExecutionPolicy Bypass -File scripts/run-backend.ps1
```

Mở terminal thứ hai:

```powershell
cd frontend
npm.cmd ci       # chỉ cần khi dependencies chưa cài
npm.cmd run dev
```

Mở `http://127.0.0.1:5173`. Dùng cùng hostname `127.0.0.1` cho trình duyệt vì session cookie và CSRF phụ thuộc vào cùng origin qua proxy. Nếu cổng frontend đang bận, Vite chọn cổng kế tiếp; khi đó dừng Vite cũ hoặc dùng đúng URL mà Vite in ra. API trực tiếp: `http://127.0.0.1:18081/api`; Mailpit: `http://127.0.0.1:8025`.

Đọc `DEMO_PASSWORD` từ `.local/env.ps1` để đăng nhập. Không chia sẻ file này, không đưa mật khẩu lên Git. Nếu bảng users đã có tài khoản, seed không ghi đè mật khẩu. Nếu đăng nhập không được, kiểm tra backend/MySQL, cổng đang dùng, tài khoản đã có trong database và mật khẩu đã seed.

> Lưu ý dữ liệu: thao tác trong database `library` là dữ liệu local được lưu lại. Không xóa `.local` để “reset” vì có thể mất database và bản sao lưu. Chỉ chạy kịch bản phá/ghi dữ liệu trong môi trường local thử nghiệm.

## 5. Danh sách kiểm tra thủ công

Các mã sách seed như `LIB-1-1` có thể đã được mượn hoặc thay đổi trạng thái. Trước khi kiểm tra giao dịch, xác nhận mã còn khả dụng trên giao diện; nếu đã dùng, tạo sách/cuốn mới bằng mã riêng, ví dụ `MANUAL-YYYYMMDD-A`.

| Mã | Vai trò | Nội dung kiểm tra | Kết quả mong đợi |
| --- | --- | --- | --- |
| M01 | Chưa đăng nhập | Mở `/home`, tìm từ khóa, chọn tra cứu | Trang giới thiệu hiển thị; danh mục yêu cầu đăng nhập và giữ từ khóa để tìm sau đăng nhập |
| M02 | Reader | Đăng nhập `student`; tìm sách, lọc thể loại/năm/còn sách, mở chi tiết | Kết quả và thông tin cuốn/vị trí hiển thị; Reader không thấy thao tác quản lý |
| M03 | Reader | Mở Đang mượn, Lịch sử, Thông báo; đánh dấu đã đọc rồi tải lại | Chỉ thấy dữ liệu của mình; trạng thái đã đọc vẫn được lưu |
| M04 | Reader | Mở dashboard hoặc trang quản trị bằng URL trực tiếp | Bị chuyển về trang phù hợp; API quản trị trả 403 nếu gọi trực tiếp |
| M05 | Reader | Từ chi tiết một sách còn cuốn, đăng ký mượn online rồi mở Lịch sử mượn | Yêu cầu ở trạng thái chờ duyệt; cuốn được giữ và chưa xuất hiện trong Sách đang mượn |
| M05a | Reader/Thủ thư | Thủ thư duyệt yêu cầu; Reader hủy yêu cầu đã duyệt hoặc đang chờ | Hủy giải phóng cuốn; yêu cầu đã hủy không tạo phiếu mượn |
| M05b | Thủ thư | Duyệt yêu cầu, xác nhận giao cuốn tại quầy | Phiếu mượn chính thức được tạo; sách xuất hiện trong Sách đang mượn và hạn trả bắt đầu |
| M06 | Thủ thư | Thêm đầu sách, thể loại, ảnh bìa; thêm 1–2 mã vạch; sửa vị trí | Dữ liệu lưu và vẫn còn sau khi tải lại; ảnh hợp lệ được hiển thị |
| M07 | Thủ thư | Tải ảnh trên 5 MB hoặc file không phải PNG/JPEG thật | Ứng dụng từ chối và hiển thị lỗi; ảnh hiện tại không bị thay thế |
| M08 | Thủ thư | Lập phiếu cho `SV001` với mã còn khả dụng | Phiếu được tạo, mã sách chuyển sang đang mượn và bạn đọc nhìn thấy trong Đang mượn |
| M09 | Thủ thư | Thử mã đang mượn hoặc gửi lặp một mã; thử vượt hạn mức | Báo lỗi nghiệp vụ, không tạo phiếu dở dang hoặc làm thay đổi trạng thái sai |
| M10 | Thủ thư | Trả một cuốn tốt rồi trả cuốn còn lại hư hỏng với lý do/phí | Trạng thái trả và phí phản ánh đúng; không nhận trả cùng cuốn lần thứ hai |
| M11 | Thủ thư | Ghi nhận mất sách, sau đó đóng nghĩa vụ với căn cứ | Cuốn mang trạng thái LOST; nghĩa vụ được đóng có dấu vết và không chuyển về khả dụng |
| M12 | Thủ thư | Thu một phần phí, xem sổ thu, thu nốt; thử thu vượt nợ | Nợ giảm đúng; vượt nợ bị chặn; lịch sử thu giữ từng lần |
| M13 | Admin | Tạo tài khoản, khóa/mở tài khoản, đổi vai trò tài khoản thử | Thông tin/trạng thái cập nhật; phiên cũ bị thu hồi khi thay đổi quyền |
| M14 | Admin | Thay quy định sinh viên/giảng viên, kiểm tra phiếu đã tạo trước đó | Quy định mới áp dụng giao dịch mới; snapshot quy định trên phiếu cũ giữ nguyên |
| M15 | Admin | Chọn kỳ báo cáo, xem và tải CSV/PDF | Tổng hợp hiển thị theo kỳ; CSV mở được, PDF mở được và chứa báo cáo |
| M16 | Admin/Thủ thư | Thử dùng chức năng thuộc vai trò còn lại | Admin không giao dịch; Thủ thư không quản lý tài khoản/quy định hoặc xuất báo cáo Admin |
| M17 | Tất cả | Đăng xuất rồi bấm Back/tải lại trang riêng tư | Session kết thúc; trang riêng tư yêu cầu đăng nhập lại |
| M18 | Reader | Quên mật khẩu với email tài khoản local, mở Mailpit và dùng liên kết reset | Email thử nghiệm xuất hiện tại cổng 8025; token dùng một lần, mật khẩu mới đăng nhập được |

### Dữ liệu mẫu ban đầu

Nếu database rỗng và profile `local` được bật, ứng dụng tạo bốn tài khoản, sáu đầu sách mẫu, 24 cuốn, hai thể loại và một phiếu mượn có hai cuốn. Tên sách seed gồm “Cấu trúc dữ liệu và giải thuật”, “Cơ sở dữ liệu”, “Lập trình hướng đối tượng với Java”, “Mạng máy tính”, “Phương pháp nghiên cứu khoa học” và “Kỹ năng học tập đại học”. Hai mã seed đầu `LIB-1-1` và `LIB-1-2` dùng cho phiếu minh họa, không đảm bảo còn khả dụng để lập giao dịch mới.

Seed đặt phí demo local là 2.000 VND/ngày; đây chỉ là dữ liệu minh họa. Admin có thể thay đổi quy định trong giao diện. Dữ liệu thư viện Huế bổ sung hoặc các giao dịch đã chạy có thể làm số đầu sách/cuốn khác với seed ban đầu.

## 6. Kiểm thử tự động của dự án

### Backend

```powershell
# Chạy bộ kiểm thử trên database riêng library_test
powershell -ExecutionPolicy Bypass -File scripts/test-backend.ps1

# Kiểm thử và đóng gói JAR
powershell -ExecutionPolicy Bypass -File scripts/test-backend.ps1 -Package
```

Script đặt profile `test` và trỏ tới `library_test`, không dùng database local `library`. Không đổi `DB_URL` sang database có dữ liệu cần giữ. Chi tiết phạm vi/kết quả đã kiểm chứng được ghi ở [VERIFICATION.md](VERIFICATION.md).

### Frontend và E2E

```powershell
cd frontend
npm.cmd run build
```

E2E Playwright cần backend, MySQL local, Chrome/Chromium và tài khoản demo; `DEMO_PASSWORD` phải có trong môi trường chạy. Từ thư mục gốc:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/test-frontend.ps1
```

E2E đi qua giao diện thật và database `library`; chúng tạo dữ liệu có hậu tố E2E. Chạy chỉ trên local thử nghiệm, không chạy trên production hoặc database quan trọng. Các spec hiện bao phủ giao diện responsive/dashboard, tài khoản/phân quyền/session, danh mục/thể loại/cuốn, mượn-trả-hư hỏng, mất sách/thu phí, vị trí sách, thông báo, báo cáo CSV/PDF, quy định và giới hạn tải ảnh. Một số kịch bản đọc/cập nhật dữ liệu local; dùng [DEMO.md](DEMO.md) để chuẩn bị demo và [VERIFICATION.md](VERIFICATION.md) để xem kết quả đã ghi nhận.

## 7. Hướng dẫn kiểm tra dành cho người dùng

Phần này dành cho người cần dùng thử website mà không cần biết API hay mã nguồn:

1. Nhờ người cài đặt mở sẵn website `http://127.0.0.1:5173` và cung cấp tài khoản cùng mật khẩu thử nghiệm. Nếu màn hình hiện “Không kết nối được máy chủ”, báo người cài đặt kiểm tra backend và MySQL; không thử đổi cổng tùy ý.
2. Đăng nhập bằng tài khoản được cấp. Tài khoản `student` phù hợp để kiểm tra tra cứu và thông tin cá nhân; `librarian` để thử quy trình tại quầy; `admin` để thử quản trị và báo cáo. Mật khẩu local lấy từ người cài đặt, không dùng mật khẩu mặc định đoán.
3. Bắt đầu với tra cứu: nhập tên sách/tác giả/ISBN, thử lọc và mở một kết quả. Xem vị trí và tình trạng cuốn. Không nhấn thao tác tạo/sửa nếu chỉ muốn xem.
4. Reader có thể kiểm tra sách đang mượn, lịch sử và thông báo; cập nhật hồ sơ nếu cần. Để mượn/trả, liên hệ người thử vai trò Thủ thư.
5. Thủ thư nên tạo một đầu sách/cuốn riêng có mã vạch bắt đầu bằng `MANUAL-` để tránh ảnh hưởng dữ liệu dùng chung. Lập phiếu bằng cuốn đang khả dụng, sau đó thử trả tốt. Chỉ thử trả hư hỏng, báo mất và thu phí khi buổi kiểm tra cho phép vì các thao tác tạo dữ liệu nghiệp vụ.
6. Admin có thể xem tài khoản, quy định và báo cáo. Nếu thay quy định để thử, ghi lại giá trị cũ và khôi phục sau đó. Không khóa/đổi vai trò tài khoản đang dùng.
7. Đăng xuất sau khi hoàn tất. Ghi lại màn hình, thao tác, kết quả mong đợi và thông báo lỗi để gửi người hỗ trợ; không gửi mật khẩu, file `.local/env.ps1` hoặc token reset.

Các khoản phí, email và giao dịch trong môi trường demo chỉ là dữ liệu mô phỏng. Pre-Order hiện chỉ giới thiệu tính năng dự kiến; không có thao tác đặt trước.
