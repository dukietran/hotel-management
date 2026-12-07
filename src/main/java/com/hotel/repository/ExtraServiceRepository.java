package com.hotel.repository;

import com.hotel.model.ExtraService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng services (dịch vụ). Kế thừa JpaRepository nên có sẵn các hàm lưu, tìm
 * theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface ExtraServiceRepository extends JpaRepository<ExtraService, Long> {

    /**
     * Lấy mọi dịch vụ, sắp theo tên (trang quản lý).
     *
     * @return danh sách dịch vụ
     */
    List<ExtraService> findAllByOrderByNameAsc();

    /**
     * Lấy các dịch vụ đang bán, sắp theo tên (lễ tân chọn khi ghi dịch vụ).
     *
     * @return danh sách dịch vụ đang bán
     */
    List<ExtraService> findByActiveTrueOrderByNameAsc();

    /**
     * Kiểm tra đã có dịch vụ trùng tên chưa.
     *
     * @param name tên dịch vụ
     * @return true nếu đã có
     */
    boolean existsByNameIgnoreCase(String name);
}
