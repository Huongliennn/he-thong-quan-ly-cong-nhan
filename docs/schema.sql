-- Tạo database, sau đó khởi động ứng dụng bằng profile mysql.
-- Hibernate tạo/cập nhật toàn bộ 9 bảng, khóa ngoại và unique constraints từ entity.
CREATE DATABASE IF NOT EXISTS lien_workers CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lien_workers;
-- Kiểm tra schema sau lần chạy đầu:
SHOW TABLES;
-- Các bảng: department, worker, accounts, shifts, assignments,
-- attendances, work_requests, payrolls, pay_settings.
-- Không import schema 2 bảng cũ thay cho schema hiện tại.
