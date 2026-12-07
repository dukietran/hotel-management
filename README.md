# Website quản lý khách sạn – Thanh Bình Hotel

Bài tập lớn môn **Kỹ thuật lập trình hướng đối tượng** (lớp N01_N02).
Sinh viên: **Trần Trung Đức** – MSSV **K23DTCN445**.

| Hạng mục | Công nghệ |
|---|---|
| Ngôn ngữ | Java 17 |
| Framework | Spring Boot 3.2 (Spring MVC, Spring Data JPA / Hibernate, Spring Security, Bean Validation) |
| Giao diện | Thymeleaf + Bootstrap 5.3 (đóng gói sẵn, chạy được khi không có Internet) |
| CSDL | H2 trong bộ nhớ (mặc định, không cần cài) hoặc MySQL 8 (profile `mysql`) |
| Kiểm thử | JUnit 5, Spring Boot Test, MockMvc |

## 1. Chạy chương trình

**Cách 1 – NetBeans:** `File → Open Project…` → chọn thư mục `hotel-management` → bấm **Run Project (F6)**.
Đợi dòng `Started HotelManagementApplication` rồi mở <http://localhost:8080>.

**Cách 2 – nhấp đúp `run-demo.bat`:** lần đầu tự build file jar, sau đó khởi động và mở trình duyệt.

**Cách 3 – dòng lệnh:**

```bat
mvn spring-boot:run
```

Mỗi lần khởi động, CSDL H2 được tạo lại và nạp **dữ liệu mẫu theo ngày hiện tại** (luôn có khách đến, khách đi hôm nay,
đơn chờ xác nhận, lịch sử khoảng 270 lượt lưu trú để có báo cáo).

### Tài khoản demo (mật khẩu đều là `123456`)

| Tài khoản | Vai trò | Ghi chú |
|---|---|---|
| `quanly` | Quản lý | Toàn quyền, gồm cả chức năng lễ tân |
| `letan` | Lễ tân | Quầy lễ tân |
| `khach01` | Khách hàng | Nguyễn Văn An: có đơn đến hôm nay, đơn chờ xác nhận, đơn cần đánh giá |
| `khach02` | Khách hàng | Trần Thị Bình: đang ở phòng 301, trả phòng hôm nay |

Mã khuyến mãi mẫu: `GIAM10` (giảm 10%), `GIAM200K` (giảm 200.000 đ), `TET2026` (hết hạn), `VIP20` (đang tắt).

Xem bảng dữ liệu: đăng nhập `quanly` → mở <http://localhost:8080/h2-console>
(sửa JDBC URL thành `jdbc:h2:mem:hoteldb`, User `sa`, mật khẩu để trống → Connect).
Các câu SQL thống kê mẫu (đếm phòng, theo loại phòng, phòng trống, doanh thu…) nằm trong `database/cau-lenh-thong-ke.sql`.

### Chạy với MySQL (tùy chọn)

1. Cài MySQL Server 8, sửa tài khoản trong `src/main/resources/application-mysql.properties` (mặc định `root` / `123456`).
2. (Tùy chọn) chạy `database/schema-mysql.sql` trong MySQL Workbench để tạo đúng lược đồ đã thiết kế.
3. Nhấp đúp `run-mysql.bat`, hoặc trong NetBeans: chuột phải vào dự án → Run Maven → **Chạy với MySQL**
   (tương đương lệnh `mvn spring-boot:run -Dspring-boot.run.profiles=mysql`).
   Bảng được tạo tự động nếu chưa có, dữ liệu được giữ lại giữa các lần chạy.

### Chạy kiểm thử tự động

```bat
mvn test
```

27 bài kiểm thử trong 3 lớp: `DomainModelTest` (kiểm thử đơn vị lớp mô hình), `HotelFlowIntegrationTest`
(chạy toàn bộ ứng dụng: hiển thị mọi trang, luồng nghiệp vụ của 4 tác nhân, phân quyền) và `SqlReportQueriesTest`
(chạy các câu SQL trong `database/cau-lenh-thong-ke.sql` trên CSDL H2 có dữ liệu mẫu).

## 2. Danh sách 24 chức năng

| # | Tác nhân | Chức năng | Đường dẫn |
|---|---|---|---|
| 1 | Khách vãng lai | Xem trang chủ: loại phòng, tiện nghi, đánh giá | `/` |
| 2 | Khách vãng lai | Tìm phòng trống theo ngày, số khách, loại phòng, khoảng giá | `/rooms/search` |
| 3 | Khách vãng lai | Xem chi tiết loại phòng và đánh giá | `/room-types/{id}` |
| 4 | Khách vãng lai | Đăng ký tài khoản | `/register` |
| 5 | Khách hàng | Đăng nhập / đăng xuất (chuyển trang theo vai trò) | `/login` |
| 6 | Khách hàng | Đặt phòng trực tuyến: chọn nhiều phòng, áp mã khuyến mãi | `/booking/new` |
| 7 | Khách hàng | Xem danh sách và chi tiết đơn của mình | `/my/bookings` |
| 8 | Khách hàng | Hủy đơn trước ngày nhận phòng | `/my/bookings/{id}` |
| 9 | Khách hàng | Đánh giá sau khi trả phòng | `/my/bookings/{id}` |
| 10 | Mọi người dùng | Cập nhật thông tin cá nhân, đổi mật khẩu | `/account/profile` |
| 11 | Lễ tân | Tổng quan hôm nay, sơ đồ phòng theo ngày, cập nhật tình trạng phòng | `/staff`, `/staff/rooms` |
| 12 | Lễ tân | Tìm kiếm, xác nhận, hủy đơn đặt phòng | `/staff/bookings` |
| 13 | Lễ tân | Đặt phòng tại quầy (khách mới hoặc khách có sẵn) | `/staff/bookings/new` |
| 14 | Lễ tân | Nhận phòng: đối chiếu CCCD, đổi phòng nếu cần | `/staff/bookings/{id}` |
| 15 | Lễ tân | Ghi nhận dịch vụ phát sinh | `/staff/bookings/{id}` |
| 16 | Lễ tân | Trả phòng và lập hóa đơn | `/staff/bookings/{id}` |
| 17 | Lễ tân | Thu tiền (tiền mặt / thẻ / chuyển khoản, nhiều lần), in hóa đơn | `/staff/invoices/{id}` |
| 18 | Lễ tân | Tra cứu và cập nhật hồ sơ khách hàng | `/staff/customers` |
| 19 | Quản lý | Báo cáo: doanh thu theo ngày / tháng, công suất phòng, theo loại phòng | `/admin/reports` |
| 20 | Quản lý | Quản lý loại phòng và tiện nghi | `/admin/room-types`, `/admin/amenities` |
| 21 | Quản lý | Quản lý phòng | `/admin/rooms` |
| 22 | Quản lý | Quản lý dịch vụ và mã khuyến mãi | `/admin/services`, `/admin/promotions` |
| 23 | Quản lý | Quản lý nhân viên, đặt lại mật khẩu, khóa / mở khóa tài khoản | `/admin/employees` |
| 24 | Quản lý | Kiểm duyệt (ẩn / hiện) đánh giá | `/admin/reviews` |

## 3. Kịch bản demo gợi ý (khoảng 10 phút)

1. **Khách vãng lai** – trang chủ → *Tìm phòng trống* (đổi ngày, lọc loại phòng) → xem chi tiết loại phòng.
2. **Đăng ký** một tài khoản mới, đăng nhập lại bằng tài khoản đó (hoặc dùng `khach01`).
3. **Khách hàng `khach01`** – chọn 1–2 phòng → *Tiếp tục đặt phòng* → nhập mã `GIAM10` → *Xác nhận*.
   Thử đặt lại đúng phòng đó cùng ngày để thấy hệ thống chặn đặt trùng.
   Vào *Đơn đặt phòng của tôi*: hủy một đơn, gửi đánh giá cho đơn đã trả phòng.
4. **Lễ tân `letan`** – *Tổng quan hôm nay*:
   - xác nhận đơn trực tuyến vừa tạo;
   - *Nhận phòng* cho khách đến hôm nay (nhập CCCD, có thể đổi phòng);
   - thêm dịch vụ (ăn sáng, giặt ủi…);
   - *Trả phòng* cho khách đi hôm nay → hóa đơn tự lập, có trừ khuyến mãi;
   - thu tiền 2 lần (tiền mặt + chuyển khoản) → *In hóa đơn*;
   - *Sơ đồ phòng*: phòng vừa trả chuyển sang "Đang dọn" → bấm "Sẵn sàng";
   - *Đặt phòng tại quầy* cho khách mới.
5. **Quản lý `quanly`** – *Báo cáo thống kê* (7 / 30 / 90 ngày); thêm loại phòng, phòng, dịch vụ, mã khuyến mãi;
   tạo tài khoản lễ tân mới; ẩn đánh giá quảng cáo (1 sao) và kiểm tra trang chủ; khóa tài khoản `khach02` rồi thử đăng nhập.

## 4. Cấu trúc mã nguồn

```
src/main/java/com/hotel
├── model/        Lớp nghiệp vụ (entity JPA) + enum: User, Customer, Booking, Invoice, Payment…
├── repository/   Truy cập CSDL (Spring Data JPA)
├── service/      Xử lý nghiệp vụ: BookingService, FrontDeskService (interface + lớp cài đặt), AccountService…
├── web/          Controller (Spring MVC) theo từng khu vực: công khai, khách hàng, lễ tân, quản lý
├── security/     Đăng nhập, phân quyền theo vai trò
├── dto/          Đối tượng nhận dữ liệu từ form
└── config/       DataSeeder: nạp dữ liệu mẫu
src/main/resources
├── templates/    Giao diện Thymeleaf (public, customer, staff, admin, account, error)
└── static/       CSS, JavaScript, hình minh họa SVG
```

Mọi lớp, hàm, thuộc tính trong mã Java đều có chú thích Javadoc tiếng Việt (mô tả, `@param`, `@return`, `@throws`); các hàm trong `static/js/app.js` có chú thích JSDoc. Dự án không gọi API bên ngoài: Bootstrap được đóng gói sẵn (webjar), ảnh minh họa là tệp SVG cục bộ.

## 5. Điểm hướng đối tượng chính (gợi ý trả lời vấn đáp)

| Nguyên lý / mẫu | Thể hiện trong mã nguồn |
|---|---|
| **Kế thừa** | `User` ← `Customer`, `Employee` ← `Receptionist`, `Manager`; `Payment` ← `CashPayment`, `CardPayment`, `TransferPayment` (JPA `SINGLE_TABLE`) |
| **Trừu tượng** | `User`, `Employee`, `Payment` là lớp abstract; `DiscountPolicy`, `BookingService`, `FrontDeskService` là interface |
| **Đa hình** | `User.getRole()` mỗi lớp con trả vai trò riêng; `Payment.process()` mỗi hình thức tự kiểm tra dữ liệu; `Invoice.calculate(DiscountPolicy)` không cần biết loại giảm giá |
| **Đóng gói** | Trạng thái chỉ đổi qua phương thức nghiệp vụ: `Booking.confirm() / checkIn() / checkOut()`, `Room.occupy() / release()`, `Invoice.addPayment()`; không có setter tùy tiện |
| **Strategy** | `DiscountPolicy` ← `PercentDiscount`, `FixedAmountDiscount`, `NoDiscount` |
| **Factory Method** | `Promotion.toPolicy()`, `PaymentFactory.create(...)` |
| **Null Object** | `NoDiscount` thay cho kiểm tra `null` khi đơn không có khuyến mãi |
| **Phân tầng** | Controller → Service → Repository; tiêm phụ thuộc qua constructor (`BookingService`, `FrontDeskService` được tiêm qua interface) |
| **Chống đặt trùng** | Khóa bản ghi phòng (`SELECT … FOR UPDATE`) rồi đếm đơn giao ngày trong `BookingServiceImpl`; giao dịch chạy ở mức cô lập `READ COMMITTED` để câu đếm thấy cả đơn vừa được lưu |
