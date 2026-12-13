# Liên HR — Quản lý công nhân, chấm công và tính lương

**Tạ Thị Hương Liên · K24DTCN023 · D24TXCN01-K**

Java 17+ · Spring Boot 3.5 · Spring MVC/Thymeleaf · Spring Security · JPA · MySQL 8.

## Chạy bằng NetBeans + XAMPP
Xem [hướng dẫn NetBeans + XAMPP](docs/NETBEANS_XAMPP.md). Đã có `nbactions.xml`: Run Project dùng MySQL XAMPP tại cổng 3306, tài khoản `root`, mật khẩu rỗng theo cấu hình mặc định.

## Chạy thử nhanh
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo -Dspring-boot.run.arguments=--app.seed-demo=true
```
Hoặc sau `mvn package`:
```bash
java -jar target/worker-management-1.0.0.jar --spring.profiles.active=demo --app.seed-demo=true
```
Mở **http://localhost:8081/portal**. Demo dùng H2 lưu tại `data/lien`, không cần MySQL.

| Tài khoản | Mật khẩu mặc định | Vai trò |
|---|---|---|
| nhansu | Lien@12345 | HR |
| quandoc | Demo@12345 | Quản đốc xưởng mẫu |
| congnhan | Demo@12345 | Công nhân mẫu |

Hai tài khoản mẫu và ca sáng/chiều/đêm chỉ được tạo khi bật `app.seed-demo=true` trong profile demo. Không bật cờ này khi dùng dữ liệu thật. HR được tạo từ `ADMIN_USERNAME` / `ADMIN_PASSWORD` nếu tên đó chưa tồn tại trong database. Sau lần đầu, mật khẩu được lưu BCrypt trong database; dùng trang Cá nhân để đổi.

## Chạy MySQL
1. Cài JDK 17+, Maven 3.9+, MySQL 8.
2. Tạo database `lien_workers` charset `utf8mb4`.
3. Đặt `DB_USERNAME`, `DB_PASSWORD`; tùy chọn `DB_URL` mặc định là `jdbc:mysql://localhost:3306/lien_workers?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Bangkok`.
4. Chạy `mvn spring-boot:run` (mặc định profile mysql).

Hoặc `docker compose up --build -d` để chạy MySQL và ứng dụng. Cấu hình mật khẩu trong compose dành cho máy cá nhân. Biến `PORT` đổi cổng ứng dụng khi chạy trực tiếp.

Hibernate tạo/cập nhật 9 bảng: `department`, `worker`, `accounts`, `shifts`, `assignments`, `attendances`, `work_requests`, `payrolls`, `pay_settings`. Giữ tên hai bảng cũ để nâng cấp bản trước. Sao lưu database trước khi nâng cấp; `ddl-auto=update` phù hợp bài tập, môi trường thật cần migration được quản lý.

## Quy trình sử dụng
1. **HR:** tạo phòng ban, hồ sơ công nhân; chỉnh phòng ban trong hồ sơ để điều chuyển. Thiết lập hợp đồng, đơn giá, chức vụ, trạng thái, phụ cấp. Cấp tài khoản liên kết hồ sơ và chọn phân xưởng phụ trách cho quản đốc.
2. **Quản đốc:** tạo ca, phân ca cho công nhân trong xưởng; ca đêm được phép qua ngày. Hệ thống chặn ca trùng thời gian. Chấm công theo ca với trạng thái, giờ thực tế, tăng ca, sản lượng; gửi lại biểu mẫu cho cùng ca để sửa công.
3. **Công nhân:** xem hồ sơ/lịch/công cá nhân theo tháng; cập nhật SĐT, địa chỉ; đổi mật khẩu; gửi đơn nghỉ phép theo khoảng ngày, xin tăng ca hoặc khiếu nại. Theo dõi trạng thái, người duyệt và phản hồi.
4. **HR / quản đốc:** duyệt hoặc từ chối đơn trong phạm vi quản lý. Không tự duyệt đơn của mình. Quyết định duyệt đơn không tự ghi nhận công hay tăng ca; quản đốc cập nhật công thực tế sau đó.
5. **HR:** chọn tháng và công nhân để tính bản nháp, nhập thưởng/khấu trừ, sau đó chốt. Bản đã chốt không sửa lại; chặn sửa công và phân ca cùng tháng của công nhân đó. Công nhân chỉ thấy phiếu đã chốt của chính mình.
6. Xuất phiếu **Excel .xlsx**, **CSV**, hoặc mở **In / PDF → In → Lưu dưới dạng PDF** trong trình duyệt. PDF dùng hộp thoại in, không có dịch vụ tạo PDF phía server.
7. **Báo cáo:** quỹ lương 6 tháng/quý dựa trên phiếu đã chốt, nhân sự vào làm theo tháng và tỷ lệ trạng thái công theo ca, biểu đồ trực quan.

Tất cả vai trò có thể đổi mật khẩu. HR khóa/mở khóa tài khoản; khóa có hiệu lực cả với phiên đăng nhập đang mở. Hồ sơ đã được tham chiếu bởi công, lương hoặc tài khoản không xóa được; chuyển sang trạng thái Ngừng làm để giữ lịch sử.

## Công thức và quy ước
- Chính thức: `lương cơ bản / ngày chuẩn × số ngày công`.
- Thời vụ: `tổng (giờ công × hệ số ca) × đơn giá giờ`.
- Sản phẩm: `tổng sản lượng × đơn giá sản phẩm`.
- Quản đốc: `lương cơ bản + thưởng KPI`.
- Tăng ca: `giờ TC × đơn giá giờ × hệ số TC`. Với hợp đồng khác thời vụ, đơn giá giờ = lương cơ bản / ngày chuẩn / 8.
- Phụ cấp: cố định + lương cơ bản × hệ số phụ cấp. Hệ số nhập dạng thập phân (0.1 = 10%).
- Thực lĩnh: lương công/SP + tăng ca + phụ cấp + thưởng − khấu trừ; tối thiểu 0 VND, làm tròn tới đồng.
- Đi làm, đi muộn, nghỉ có phép tính ngày công; một ngày nhiều ca chỉ tính một ngày. Nghỉ không phép không tính ngày. Nghỉ có phép/không phép phải có giờ/sản lượng bằng 0. Đi muộn không tự trừ tiền; HR nhập khấu trừ. Chấm công tương lai bị chặn.
- Ngày chuẩn mặc định 26, hệ số tăng ca 1.5; HR cấu hình tại Bảng lương. Thay đổi chỉ tác động lần tính bản nháp sau đó, không sửa phiếu đã chốt.

Đây là quy tắc bài tập được công khai trong giao diện, không phải bộ quy tắc đầy đủ về thuế, bảo hiểm hoặc chế độ lao động.

## Kiểm thử và thiết kế OOP
`mvn test` / `mvn package`.

Kiểm thử gồm CRUD cũ, phân quyền, đăng nhập DB, cách tính đa hình, phân ca đúng/sai phạm vi, chấm công, duyệt đơn, chốt lương, khóa công, giới hạn truy cập phiếu lương và render giao diện các vai trò. Test dùng H2 ở chế độ MySQL; cần kiểm tra thêm bằng MySQL thật khi triển khai.

`SalaryPolicy` là lớp trừu tượng; `Official`, `Temporary`, `Product`, `Manager` kế thừa và override `regular()`. Factory `SalaryPolicy.create()` lựa chọn lớp theo loại hợp đồng. Controller không tự tính lương, service gọi đa hình. Các entity/repository/service/controller chia tầng; transaction và khóa dòng công nhân bảo vệ việc chấm công/chốt lương. Spring quản lý DataSource/connection pool; không tự tạo Singleton kết nối JDBC.

Giới hạn: danh sách hiện chưa phân trang; một quản đốc phụ trách một phòng ban; chưa lưu lịch sử từng phiên bản hợp đồng/điều chuyển; phiếu lương lưu ảnh chụp các khoản tại thời điểm tính. Báo cáo biến động hiện đếm nhân sự vào làm, chưa có sổ lịch sử nghỉ việc. Cần bổ sung audit log/migration và phân trang nếu triển khai thực tế.
