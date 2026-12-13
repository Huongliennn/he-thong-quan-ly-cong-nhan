# Kiểm thử và nghiệm thu

Chạy `mvn test`. Hai lớp: ManagementTests và PortalTests.

Thử tay với demo:
1. HR vào Hồ sơ, Hợp đồng, Tài khoản, kiểm tra tài khoản mẫu và xưởng mẫu.
2. Quản đốc phân ca hôm nay cho công nhân mẫu. Thử phân hai ca trùng giờ: phải báo lỗi.
3. Chấm công 8 giờ, tăng ca 2 giờ, sản lượng 10.
4. Công nhân xem lịch/công đúng tháng, gửi nghỉ phép từ ngày đến ngày. Thử đảo khoảng ngày: báo lỗi.
5. Quản đốc duyệt; công nhân thấy Đã duyệt và nội dung phản hồi.
6. HR tính nháp rồi chốt. Công nhân thấy chi tiết từng khoản; tải .xlsx, mở bằng Excel/LibreOffice; In / PDF để lưu PDF.
7. Quản đốc sửa công tháng đã chốt: bị từ chối. HR tính lại phiếu đã chốt: bị từ chối.
8. Thử đổi ID phiếu lương bằng công nhân khác: HTTP 403.
9. HR khóa tài khoản công nhân đang đăng nhập: yêu cầu tiếp theo bị chặn. Mở khóa, đăng nhập lại thành công.
10. Báo cáo chọn tháng, đối chiếu quỹ lương quý và trạng thái công theo ca.

Kết quả tự động được ghi ở `target/surefire-reports/`. Cần kiểm thử MySQL thật và trình duyệt/Excel trên máy triển khai; H2 không thay thế toàn bộ kiểm thử MySQL.
