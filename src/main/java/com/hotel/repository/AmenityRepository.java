package com.hotel.repository;

import com.hotel.model.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng amenities (tiện nghi). Kế thừa JpaRepository nên có sẵn các hàm lưu,
 * tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface AmenityRepository extends JpaRepository<Amenity, Long> {

    /**
     * Lấy mọi tiện nghi, sắp theo tên A→Z.
     *
     * @return danh sách tiện nghi
     */
    List<Amenity> findAllByOrderByNameAsc();

    /**
     * Kiểm tra đã có tiện nghi trùng tên (không phân biệt hoa thường).
     *
     * @param name tên cần kiểm tra
     * @return true nếu đã tồn tại
     */
    boolean existsByNameIgnoreCase(String name);
}
