package com.hotel.repository;

import com.hotel.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng room_types (loại phòng). Kế thừa JpaRepository nên có sẵn các hàm lưu,
 * tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {

    /**
     * Lấy mọi loại phòng, giá thấp trước.
     *
     * @return danh sách loại phòng
     */
    List<RoomType> findAllByOrderByBasePriceAsc();

    /**
     * Kiểm tra đã có loại phòng trùng tên chưa.
     *
     * @param name tên loại phòng
     * @return true nếu đã có
     */
    boolean existsByNameIgnoreCase(String name);
}
