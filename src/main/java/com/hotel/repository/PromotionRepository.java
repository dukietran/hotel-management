package com.hotel.repository;

import com.hotel.model.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository (tầng truy cập dữ liệu) của bảng promotions (khuyến mãi). Kế thừa JpaRepository nên có sẵn các hàm lưu,
 * tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /**
     * Tìm khuyến mãi theo mã khách nhập (không phân biệt hoa thường).
     *
     * @param code mã khuyến mãi
     * @return khuyến mãi nếu có
     */
    Optional<Promotion> findByCodeIgnoreCase(String code);

    /**
     * Kiểm tra mã khuyến mãi đã tồn tại chưa.
     *
     * @param code mã khuyến mãi
     * @return true nếu đã có
     */
    boolean existsByCodeIgnoreCase(String code);

    /**
     * Lấy mọi khuyến mãi, hạn dùng xa nhất trước.
     *
     * @return danh sách khuyến mãi
     */
    List<Promotion> findAllByOrderByValidToDesc();
}
