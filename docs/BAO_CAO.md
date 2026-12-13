# Đề tài: Xây dựng hệ thống quản lý công nhân, chấm công và tính lương

Tạ Thị Hương Liên — K24DTCN023 — D24TXCN01-K.

## Mục tiêu
Số hóa hồ sơ, hợp đồng, quản lý tài khoản, phân ca, chấm công/sản lượng, đơn từ và bảng lương. Web Java Spring Boot, MySQL. Ba actor: Nhân sự (HR), Quản đốc (MANAGER), Công nhân (WORKER).

## Phân quyền
| Nghiệp vụ | HR | Quản đốc | Công nhân |
|---|---|---|---|
| Hồ sơ / phòng ban / hợp đồng / tài khoản | Quản lý | Xem trong xưởng | Xem của mình, sửa liên hệ |
| Ca / phân ca / chấm công | Toàn bộ | Trong xưởng phụ trách | Xem của mình |
| Đơn từ | Duyệt toàn bộ | Duyệt trong xưởng, không tự duyệt | Tạo, xem lịch sử của mình |
| Tính/chốt lương, công thức | Quản lý | Không | Không |
| Phiếu lương | Toàn bộ | Của mình, đã chốt | Của mình, đã chốt |
| Báo cáo quỹ lương, công | Có | Không | Không |

## Dữ liệu
```mermaid
erDiagram
 department ||--o{ worker : contains
 worker ||--o| accounts : identity
 department ||--o{ accounts : manager_scope
 worker ||--o{ assignments : schedule
 shifts ||--o{ assignments : shift
 assignments ||--o| attendances : daily_record
 worker ||--o{ work_requests : submits
 worker ||--o{ payrolls : receives
```
`pay_settings` lưu số ngày công chuẩn và hệ số tăng ca toàn hệ thống. Unique constraints: username; mã công nhân/phòng ban; worker–ngày–ca; attendance–assignment; worker–tháng lương. Khóa ngoại ngăn xóa dữ liệu lịch sử.

## Thiết kế hướng đối tượng
```mermaid
classDiagram
 SalaryPolicy <|-- Official
 SalaryPolicy <|-- Temporary
 SalaryPolicy <|-- Product
 SalaryPolicy <|-- Manager
 class SalaryPolicy {
  <<abstract>>
  +regular(worker, days, hours, products, settings) BigDecimal
  +create(type) SalaryPolicy
 }
 PortalController --> PortalService
 PortalService --> SalaryPolicy : polymorphic calculation
 PortalService --> PayrollRepository
 PortalService --> AttendanceRepository
```
Lớp trừu tượng biểu diễn chính sách tính lương; bốn lớp con override cách tính. Factory tạo chính sách theo hợp đồng. Mô hình liên kết thay vì phân biệt entity kế thừa giúp chuyển loại hợp đồng mà không đổi định danh công nhân. `Worker` đóng gói hồ sơ gốc qua private fields/getter/setter; các entity nghiệp vụ mới là đối tượng dữ liệu JPA, quy tắc được tập trung trong service. Không coi Spring singleton bean là tự triển khai Singleton JDBC.

## Luồng chính
HR tạo hồ sơ và tài khoản → quản đốc phân ca → quản đốc nhập công/sản lượng → công nhân xem và gửi đơn/khiếu nại → quản đốc/HR duyệt → cập nhật công thực tế → HR tính nháp, kiểm tra và chốt → công nhân xem, xuất phiếu lương.

## Toàn vẹn và bảo mật
BCrypt, CSRF, giới hạn URL theo role, kiểm tra quyền theo đối tượng phía server, kiểm tra tài khoản còn hoạt động trên mỗi yêu cầu. Quản đốc không truy cập xưởng khác, công nhân không sửa payroll/attendance. Khóa dòng công nhân cùng transaction để tuần tự hóa chấm công/chốt lương. Phiếu chốt lưu các khoản tiền riêng và cấm sửa dữ liệu công tương ứng.

Công thức, hướng dẫn vận hành và giới hạn thực tế xem README.md. Test tự động dùng H2; MySQL được cấu hình cho chạy thật và Docker Compose.
