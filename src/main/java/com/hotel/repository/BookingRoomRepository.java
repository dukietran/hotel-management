package com.hotel.repository;

import com.hotel.model.BookingRoom;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository (tầng truy cập dữ liệu) của bảng booking_rooms (phòng trong đơn). Kế thừa JpaRepository nên có sẵn các
 * hàm lưu, tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface BookingRoomRepository extends JpaRepository<BookingRoom, Long> {

    /**
     * Kiểm tra phòng đã từng được đặt chưa (đã có lịch sử thì không được xóa phòng).
     *
     * @param roomId mã phòng
     * @return true nếu phòng đã có trong đơn nào đó
     */
    boolean existsByRoomId(Long roomId);
}
