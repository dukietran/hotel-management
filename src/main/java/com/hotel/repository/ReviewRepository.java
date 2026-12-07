package com.hotel.repository;

import com.hotel.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng reviews (đánh giá). Kế thừa JpaRepository nên có sẵn các hàm lưu, tìm
 * theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Lấy mọi đánh giá, mới nhất trước (trang kiểm duyệt).
     *
     * @return danh sách đánh giá
     */
    List<Review> findAllByOrderByCreatedAtDesc();

    /**
     * Lấy các đánh giá đang hiển thị, mới nhất trước (trang chủ).
     *
     * @return danh sách đánh giá
     */
    List<Review> findByHiddenFalseOrderByCreatedAtDesc();

    /** Đánh giá đang hiển thị của các đơn có đặt loại phòng này. */
    @Query("""
            select distinct r from Review r join r.booking b join b.bookingRooms br
            where br.room.roomType.id = :typeId and r.hidden = false
            order by r.createdAt desc
            """)
    List<Review> findVisibleByRoomType(@Param("typeId") Long typeId);
}
