package com.hotel.repository;

import com.hotel.model.Booking;
import com.hotel.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng bookings (đơn đặt phòng). Kế thừa JpaRepository nên có sẵn các hàm lưu,
 * tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm. Các truy vấn phức tạp viết
 * bằng JPQL trong @Query.
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /** Đếm đơn còn hiệu lực của phòng có khoảng ngày giao với [from, to). */
    @Query("""
            select count(br) from BookingRoom br join br.booking b
            where br.room.id = :roomId
              and b.status in (com.hotel.model.BookingStatus.PENDING,
                               com.hotel.model.BookingStatus.CONFIRMED,
                               com.hotel.model.BookingStatus.CHECKED_IN)
              and b.checkInDate < :to
              and b.checkOutDate > :from
            """)
    long countOverlapping(@Param("roomId") Long roomId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Như countOverlapping nhưng bỏ qua một đơn (dùng khi đổi phòng lúc nhận phòng). */
    @Query("""
            select count(br) from BookingRoom br join br.booking b
            where br.room.id = :roomId
              and b.id <> :bookingId
              and b.status in (com.hotel.model.BookingStatus.PENDING,
                               com.hotel.model.BookingStatus.CONFIRMED,
                               com.hotel.model.BookingStatus.CHECKED_IN)
              and b.checkInDate < :to
              and b.checkOutDate > :from
            """)
    long countOverlappingExcept(@Param("roomId") Long roomId, @Param("from") LocalDate from,
                                @Param("to") LocalDate to, @Param("bookingId") Long bookingId);

    /**
     * Lấy các đơn của một khách hàng, đơn mới nhất trước.
     *
     * @param customerId mã khách hàng
     * @return danh sách đơn
     */
    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    /**
     * Lấy mọi đơn, đơn mới nhất trước.
     *
     * @return danh sách đơn
     */
    List<Booking> findAllByOrderByCreatedAtDesc();

    /**
     * Lấy các đơn theo trạng thái, sắp theo ngày nhận phòng tăng dần (ví dụ đơn chờ xác nhận).
     *
     * @param status trạng thái đơn
     * @return danh sách đơn
     */
    List<Booking> findByStatusOrderByCheckInDateAsc(BookingStatus status);

    /**
     * Lấy các đơn nhận phòng vào một ngày với trạng thái cho trước (khách đến hôm nay).
     *
     * @param checkInDate ngày nhận phòng
     * @param status trạng thái đơn
     * @return danh sách đơn
     */
    List<Booking> findByCheckInDateAndStatusOrderByIdAsc(LocalDate checkInDate, BookingStatus status);

    /**
     * Lấy các đơn trả phòng vào một ngày với trạng thái cho trước (khách đi hôm nay).
     *
     * @param checkOutDate ngày trả phòng
     * @param status trạng thái đơn
     * @return danh sách đơn
     */
    List<Booking> findByCheckOutDateAndStatusOrderByIdAsc(LocalDate checkOutDate, BookingStatus status);

    /**
     * Đếm số đơn theo trạng thái.
     *
     * @param status trạng thái đơn
     * @return số đơn
     */
    long countByStatus(BookingStatus status);

    /**
     * Kiểm tra mã khuyến mãi đã được dùng trong đơn nào chưa (đã dùng thì không được xóa).
     *
     * @param promotionId mã khuyến mãi
     * @return true nếu đã có đơn dùng
     */
    boolean existsByPromotionId(Long promotionId);

    /** Đơn còn hiệu lực có ngày ở bao phủ đêm {@code date} (dùng cho sơ đồ phòng theo ngày). */
    @Query("""
            select b from Booking b
            where b.status in (com.hotel.model.BookingStatus.PENDING,
                               com.hotel.model.BookingStatus.CONFIRMED,
                               com.hotel.model.BookingStatus.CHECKED_IN)
              and b.checkInDate <= :date and b.checkOutDate > :date
            """)
    List<Booking> findActiveOn(@Param("date") LocalDate date);

    /** Các lượt lưu trú thực tế (đã/đang ở) giao với khoảng [from, to), dùng tính công suất phòng. */
    @Query("""
            select b from Booking b
            where b.status in (com.hotel.model.BookingStatus.CHECKED_IN,
                               com.hotel.model.BookingStatus.CHECKED_OUT)
              and b.checkInDate < :to and b.checkOutDate > :from
            """)
    List<Booking> findStaysBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
