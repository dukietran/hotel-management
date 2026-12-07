package com.hotel.repository;

import com.hotel.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng payments (các lần thanh toán). Kế thừa JpaRepository nên có sẵn các hàm
 * lưu, tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Lấy các lần thanh toán trong khoảng thời gian [from, to), dùng tính doanh thu.
     *
     * @param from thời điểm bắt đầu (tính cả)
     * @param to thời điểm kết thúc (không tính)
     * @return danh sách thanh toán
     */
    List<Payment> findByPaidAtGreaterThanEqualAndPaidAtLessThan(LocalDateTime from, LocalDateTime to);
}
