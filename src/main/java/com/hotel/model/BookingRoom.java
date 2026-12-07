package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/** Một dòng phòng trong đơn; chốt giá phòng tại thời điểm đặt. */
@Entity
@Table(name = "booking_rooms", uniqueConstraints = @UniqueConstraint(columnNames = {"booking_id", "room_id"}))
public class BookingRoom {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Đơn đặt phòng chứa dòng này. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    /** Phòng được đặt. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private Room room;

    /** Giá một đêm chốt lúc đặt; quản lý đổi giá sau đó không ảnh hưởng đơn cũ. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerNight;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected BookingRoom() {
    }

    /**
     * Tạo dòng phòng trong đơn; chỉ Booking.addRoom() gọi.
     *
     * @param booking đơn đặt phòng
     * @param room phòng được đặt
     * @param pricePerNight giá một đêm, không âm
     * @throws BusinessException nếu giá không hợp lệ
     */
    BookingRoom(Booking booking, Room room, BigDecimal pricePerNight) {
        if (pricePerNight == null || pricePerNight.signum() < 0) {
            throw new BusinessException("Giá phòng không hợp lệ.");
        }
        this.booking = booking;
        this.room = room;
        this.pricePerNight = pricePerNight;
    }

    /**
     * Tính tiền của phòng này cho số đêm ở.
     *
     * @param nights số đêm
     * @return giá mỗi đêm × số đêm
     */
    public BigDecimal subtotal(long nights) {
        return pricePerNight.multiply(BigDecimal.valueOf(nights));
    }

    /** Lễ tân đổi sang phòng khác khi nhận phòng (giữ nguyên giá đã chốt). */
    public void changeRoom(Room newRoom) {
        this.room = newRoom;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về đơn đặt phòng chứa dòng này. */
    public Booking getBooking() {
        return booking;
    }

    /** Trả về phòng được đặt. */
    public Room getRoom() {
        return room;
    }

    /** Trả về giá một đêm chốt lúc đặt; quản lý đổi giá sau đó không ảnh hưởng đơn cũ. */
    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }
}
