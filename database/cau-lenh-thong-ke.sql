-- =====================================================================
--  Các câu SQL thống kê dùng khi báo cáo (chạy được trên H2 và MySQL 8)
--  H2 Console: đăng nhập web bằng tài khoản quanly → http://localhost:8080/h2-console
--  JDBC URL: jdbc:h2:mem:hoteldb | User: sa | Password: (để trống)
--  Chạy lần lượt từng câu (bôi đen một câu rồi bấm Run Selected).
--  Kiểm thử tự động: src/test/java/com/hotel/SqlReportQueriesTest.java
-- =====================================================================

-- 1. Tổng số phòng
SELECT COUNT(*) AS tong_so_phong FROM rooms;

-- 2. Số phòng theo loại phòng (LEFT JOIN để loại chưa có phòng vẫn hiện số 0)
SELECT rt.name AS loai_phong, COUNT(r.id) AS so_phong
FROM room_types rt
LEFT JOIN rooms r ON r.room_type_id = rt.id
GROUP BY rt.id, rt.name
ORDER BY so_phong DESC, rt.name;

-- 3. Số phòng theo tình trạng
SELECT status AS tinh_trang, COUNT(*) AS so_phong
FROM rooms
GROUP BY status
ORDER BY so_phong DESC, status;

-- 4. Số phòng còn trống đêm nay, theo loại phòng
SELECT rt.name AS loai_phong, COUNT(r.id) AS phong_trong
FROM rooms r
JOIN room_types rt ON rt.id = r.room_type_id
WHERE r.status <> 'MAINTENANCE'
  AND NOT EXISTS (
      SELECT 1
      FROM booking_rooms br
      JOIN bookings b ON b.id = br.booking_id
      WHERE br.room_id = r.id
        AND b.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN')
        AND b.check_in_date <= CURRENT_DATE
        AND b.check_out_date > CURRENT_DATE)
GROUP BY rt.name
ORDER BY rt.name;

-- 5. Số phòng còn trống cho một khoảng ngày (đổi 2 ngày cho phù hợp)
SELECT COUNT(*) AS so_phong_trong
FROM rooms r
WHERE r.status <> 'MAINTENANCE'
  AND NOT EXISTS (
      SELECT 1
      FROM booking_rooms br
      JOIN bookings b ON b.id = br.booking_id
      WHERE br.room_id = r.id
        AND b.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN')
        AND b.check_in_date < DATE '2026-11-21'
        AND b.check_out_date > DATE '2026-11-19');

-- 6. Số đơn đặt phòng theo trạng thái
SELECT status AS trang_thai, COUNT(*) AS so_don
FROM bookings
GROUP BY status
ORDER BY so_don DESC;

-- 7. Số người dùng theo vai trò
SELECT user_type AS vai_tro, COUNT(*) AS so_nguoi
FROM users
GROUP BY user_type
ORDER BY so_nguoi;

-- 8. Doanh thu theo tháng (tiền đã thu)
SELECT YEAR(paid_at) AS nam, MONTH(paid_at) AS thang, SUM(amount) AS doanh_thu
FROM payments
GROUP BY YEAR(paid_at), MONTH(paid_at)
ORDER BY nam, thang;

-- 9. Loại phòng được đặt nhiều nhất (không tính đơn đã hủy)
SELECT rt.name AS loai_phong, COUNT(*) AS so_luot_dat
FROM booking_rooms br
JOIN bookings b    ON b.id = br.booking_id
JOIN rooms r       ON r.id = br.room_id
JOIN room_types rt ON rt.id = r.room_type_id
WHERE b.status <> 'CANCELLED'
GROUP BY rt.name
ORDER BY so_luot_dat DESC;

-- 10. Dịch vụ dùng nhiều nhất
SELECT s.name AS dich_vu, SUM(su.quantity) AS so_luong,
       SUM(su.quantity * su.unit_price) AS thanh_tien
FROM service_usages su
JOIN services s ON s.id = su.service_id
GROUP BY s.name
ORDER BY thanh_tien DESC;

-- 11. Loại phòng có từ 3 phòng trở lên (ví dụ HAVING)
SELECT rt.name AS loai_phong, COUNT(r.id) AS so_phong
FROM room_types rt
JOIN rooms r ON r.room_type_id = rt.id
GROUP BY rt.name
HAVING COUNT(r.id) >= 3;
