package com.hotel.repository;

import com.hotel.model.ServiceUsage;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository (tầng truy cập dữ liệu) của bảng service_usages (dịch vụ khách đã dùng). Kế thừa JpaRepository nên có
 * sẵn các hàm lưu, tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface ServiceUsageRepository extends JpaRepository<ServiceUsage, Long> {

    /**
     * Kiểm tra dịch vụ đã có khách dùng chưa (đã dùng thì chỉ được ngừng, không xóa).
     *
     * @param serviceId mã dịch vụ
     * @return true nếu đã có khách dùng
     */
    boolean existsByServiceId(Long serviceId);
}
