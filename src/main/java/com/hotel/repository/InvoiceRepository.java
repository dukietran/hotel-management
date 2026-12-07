package com.hotel.repository;

import com.hotel.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository (tầng truy cập dữ liệu) của bảng invoices (hóa đơn). Kế thừa JpaRepository nên có sẵn các hàm lưu, tìm
 * theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    /**
     * Tìm hóa đơn của một đơn đặt phòng.
     *
     * @param bookingId mã đơn
     * @return hóa đơn nếu đã lập
     */
    Optional<Invoice> findByBookingId(Long bookingId);

    /**
     * Lấy mọi hóa đơn, mới nhất trước.
     *
     * @return danh sách hóa đơn
     */
    List<Invoice> findAllByOrderByIssuedAtDesc();
}
