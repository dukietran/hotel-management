package com.hotel.repository;

import com.hotel.model.Room;
import com.hotel.model.RoomStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository (tầng truy cập dữ liệu) của bảng rooms (phòng). Kế thừa JpaRepository nên có sẵn các hàm lưu, tìm theo
 * id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm. Có truy vấn tìm phòng trống và khóa
 * dòng phòng chống đặt trùng.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * Lấy mọi phòng, sắp theo số phòng.
     *
     * @return danh sách phòng
     */
    List<Room> findAllByOrderByRoomNumberAsc();

    /**
     * Lấy mọi phòng, sắp theo tầng rồi số phòng (trang quản lý phòng, sơ đồ phòng).
     *
     * @return danh sách phòng
     */
    List<Room> findAllByOrderByFloorAscRoomNumberAsc();

    /**
     * Kiểm tra số phòng đã tồn tại chưa.
     *
     * @param roomNumber số phòng
     * @return true nếu đã có
     */
    boolean existsByRoomNumberIgnoreCase(String roomNumber);

    /**
     * Đếm số phòng thuộc một loại phòng (loại còn phòng thì không được xóa).
     *
     * @param roomTypeId mã loại phòng
     * @return số phòng
     */
    long countByRoomTypeId(Long roomTypeId);

    /**
     * Đếm số phòng theo tình trạng (trang tổng quan lễ tân).
     *
     * @param status tình trạng phòng
     * @return số phòng
     */
    long countByStatus(RoomStatus status);

    /** Khóa dòng phòng (SELECT ... FOR UPDATE) để hai người không đặt trùng cùng lúc. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> lockById(@Param("id") Long id);

    /** Phòng trống: không bảo trì, đủ sức chứa, đúng bộ lọc và không có đơn còn hiệu lực trùng ngày. */
    @Query("""
            select r from Room r join r.roomType t
            where r.status <> com.hotel.model.RoomStatus.MAINTENANCE
              and t.capacity >= :guests
              and (:typeId is null or t.id = :typeId)
              and (:minPrice is null or t.basePrice >= :minPrice)
              and (:maxPrice is null or t.basePrice <= :maxPrice)
              and not exists (
                  select br.id from BookingRoom br join br.booking b
                  where br.room = r
                    and b.status in (com.hotel.model.BookingStatus.PENDING,
                                     com.hotel.model.BookingStatus.CONFIRMED,
                                     com.hotel.model.BookingStatus.CHECKED_IN)
                    and b.checkInDate < :checkOut
                    and b.checkOutDate > :checkIn)
            order by t.basePrice, r.roomNumber
            """)
    List<Room> findAvailable(@Param("checkIn") LocalDate checkIn,
                             @Param("checkOut") LocalDate checkOut,
                             @Param("guests") int guests,
                             @Param("typeId") Long typeId,
                             @Param("minPrice") BigDecimal minPrice,
                             @Param("maxPrice") BigDecimal maxPrice);
}
