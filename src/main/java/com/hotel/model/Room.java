package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Một phòng cụ thể (số phòng, tầng) thuộc một loại phòng.
 * Trạng thái "đã đặt" không lưu ở đây vì phụ thuộc khoảng ngày; hệ thống tính từ các đơn đặt phòng.
 */
@Entity
@Table(name = "rooms")
public class Room {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Số phòng (không trùng), ví dụ 101. */
    @Column(nullable = false, unique = true, length = 10)
    private String roomNumber;

    /** Tầng. */
    @Column(nullable = false)
    private int floor;

    /** Tình trạng vật lý: sẵn sàng, có khách, đang dọn, bảo trì. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomStatus status = RoomStatus.AVAILABLE;

    /** Loại phòng (quan hệ n-1 với RoomType). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "room_type_id")
    private RoomType roomType;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Room() {
    }

    /**
     * Tạo phòng mới.
     *
     * @param roomNumber số phòng
     * @param floor tầng
     * @param roomType loại phòng
     */
    public Room(String roomNumber, int floor, RoomType roomType) {
        update(roomNumber, floor, roomType);
    }

    /**
     * Cập nhật số phòng, tầng và loại phòng sau khi kiểm tra dữ liệu.
     *
     * @param roomNumber số phòng
     * @param floor tầng
     * @param roomType loại phòng
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    public void update(String roomNumber, int floor, RoomType roomType) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new BusinessException("Số phòng không được để trống.");
        }
        if (roomType == null) {
            throw new BusinessException("Hãy chọn loại phòng.");
        }
        this.roomNumber = roomNumber.trim();
        this.floor = floor;
        this.roomType = roomType;
    }

    /**
     * Cho biết phòng có nhận khách được ngay không (đang ở tình trạng Sẵn sàng).
     *
     * @return true nếu phòng đang Sẵn sàng
     */
    public boolean isReadyForCheckIn() {
        return status == RoomStatus.AVAILABLE;
    }

    /** Khách nhận phòng: chỉ cho phép khi phòng đang sẵn sàng. */
    public void occupy() {
        if (!isReadyForCheckIn()) {
            throw new BusinessException("Phòng " + roomNumber + " đang ở trạng thái \""
                    + status.getLabel() + "\", chưa thể nhận khách. Hãy đổi phòng hoặc cập nhật trạng thái phòng.");
        }
        status = RoomStatus.OCCUPIED;
    }

    /** Khách trả phòng: phòng chuyển sang đang dọn. */
    public void release() {
        status = RoomStatus.CLEANING;
    }

    /**
     * Chuyển phòng sang Sẵn sàng (sau khi dọn xong hoặc hết bảo trì); không áp dụng cho phòng đang có khách.
     *
     * @throws BusinessException nếu phòng đang có khách
     */
    public void markReady() {
        if (status == RoomStatus.OCCUPIED) {
            throw new BusinessException("Phòng " + roomNumber + " đang có khách, không thể chuyển sang sẵn sàng.");
        }
        status = RoomStatus.AVAILABLE;
    }

    /**
     * Chuyển phòng sang Bảo trì để tạm ngừng cho thuê; không áp dụng cho phòng đang có khách.
     *
     * @throws BusinessException nếu phòng đang có khách
     */
    public void markMaintenance() {
        if (status == RoomStatus.OCCUPIED) {
            throw new BusinessException("Phòng " + roomNumber + " đang có khách, không thể chuyển sang bảo trì.");
        }
        status = RoomStatus.MAINTENANCE;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về số phòng (không trùng), ví dụ 101. */
    public String getRoomNumber() {
        return roomNumber;
    }

    /** Trả về tầng. */
    public int getFloor() {
        return floor;
    }

    /** Trả về tình trạng vật lý: sẵn sàng, có khách, đang dọn, bảo trì. */
    public RoomStatus getStatus() {
        return status;
    }

    /** Trả về loại phòng (quan hệ n-1 với RoomType). */
    public RoomType getRoomType() {
        return roomType;
    }
}
