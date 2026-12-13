# Chạy Liên HR bằng NetBeans và XAMPP

Dự án Maven Java Spring Boot mở trực tiếp trong NetBeans. XAMPP cung cấp MySQL/MariaDB; Spring Boot có Tomcat nhúng để chạy web Java.

## 1. Chuẩn bị
- JDK 17 trở lên và NetBeans có hỗ trợ Java/Maven.
- XAMPP với dịch vụ MySQL đang chạy.
- Internet trong lần đầu để Maven tải thư viện.

## 2. Database XAMPP
1. Mở XAMPP Control Panel, Start **MySQL**.
2. Nếu dùng phpMyAdmin, Start thêm **Apache**, mở `http://localhost/phpmyadmin`.
3. Trong tab SQL, chạy:

```sql
CREATE DATABASE IF NOT EXISTS lien_workers
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Không cần tạo bảng thủ công; ứng dụng tự tạo bảng ở lần chạy đầu. Nếu MySQL XAMPP dùng cổng khác 3306 hoặc root có mật khẩu, sửa các giá trị mặc định tương ứng trong `src/main/resources/application-mysql.properties` hoặc đặt biến môi trường trước khi mở NetBeans:

- `DB_URL`: JDBC URL, ví dụ `jdbc:mysql://localhost:3307/lien_workers?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Bangkok`.
- `DB_USERNAME`: mặc định `root`.
- `DB_PASSWORD`: mặc định rỗng.

XAMPP có thể cung cấp MariaDB dù nút dịch vụ mang tên MySQL. Cấu hình hiện dùng JDBC URL `jdbc:mysql:` và MySQL Connector/J; Hibernate nhận diện dialect từ database. Cần kiểm tra kết nối với phiên bản database trên máy bạn.

## 3. Mở và chạy trong NetBeans
1. **File → Open Project**, chọn thư mục **Lien** có file `pom.xml`.
2. Chọn JDK của project từ 17 trở lên nếu IDE yêu cầu.
3. **Clean and Build** để Maven tải thư viện và đóng gói.
4. **Run Project**. File `nbactions.xml` đã ánh xạ thao tác Run sang `spring-boot:run`, dùng profile **mysql**.
5. Khi log có `Tomcat started on port 8081`, mở `http://localhost:8081/portal`.

Đăng nhập HR lần đầu: **nhansu / Lien@12345** (trừ khi bạn đã cấu hình tài khoản khác). Vào HR tạo phòng ban, hồ sơ, hợp đồng, cấp tài khoản quản đốc và công nhân. Hai tài khoản `quandoc` và `congnhan` trong hướng dẫn demo chỉ được tạo ở chế độ H2 có bật dữ liệu mẫu; database XAMPP mới chỉ có tài khoản HR.

Dữ liệu H2 của bản demo không tự chuyển sang database XAMPP.

## 4. Vai trò từng công cụ
- **NetBeans:** mở mã nguồn, build, chạy Java.
- **XAMPP MySQL/MariaDB:** lưu dữ liệu.
- **Apache + phpMyAdmin:** xem/quản trị database nếu cần.
- **Tomcat nhúng của Spring Boot:** phục vụ ứng dụng Java tại cổng 8081.

Giữ project trong thư mục làm việc của bạn; không cần chép vào `htdocs`, không cần cài thêm Tomcat trong NetBeans.

## 5. Lỗi thường gặp
- `Connection refused` / `Communications link failure`: kiểm tra MySQL đã Start, cổng JDBC đúng.
- `Access denied`: kiểm tra DB_USERNAME/DB_PASSWORD và quyền database.
- `Port 8081 already in use`: dừng bản demo trước, hoặc đổi `server.port` trong `application.properties`.
- Báo Java version không phù hợp: chọn JDK 17+ cho Maven/project.
- Nếu NetBeans chưa nhận thao tác Run: tạo Maven action với goal `spring-boot:run` và property `spring-boot.run.profiles=mysql`.

Cấu hình đã chuẩn bị cho cách chạy này; phiên làm việc hiện tại chưa kiểm thử trực tiếp trên NetBeans và XAMPP của máy bạn.
