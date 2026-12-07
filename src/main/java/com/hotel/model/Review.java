package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Đánh giá của khách sau khi trả phòng; mỗi đơn có tối đa một đánh giá. */
@Entity
@Table(name = "reviews")
public class Review {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Đơn đặt phòng được đánh giá (mỗi đơn tối đa một đánh giá). */
    @OneToOne(optional = false)
    @JoinColumn(name = "booking_id", unique = true)
    private Booking booking;

    /** Số sao từ 1 đến 5. */
    @Column(nullable = false)
    private int rating;

    /** Nhận xét của khách, có thể để trống. */
    @Column(length = 2000)
    private String comment;

    /** Đánh giá có bị quản lý ẩn khỏi trang chủ không. */
    @Column(nullable = false)
    private boolean hidden = false;

    /** Thời điểm gửi đánh giá. */
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Review() {
    }

    /**
     * Tạo đánh giá cho đơn đã trả phòng và gắn vào đơn.
     *
     * @param booking đơn đã trả phòng, chưa có đánh giá
     * @param rating số sao từ 1 đến 5
     * @param comment nhận xét, có thể để trống
     * @throws BusinessException nếu đơn chưa được đánh giá hoặc số sao không hợp lệ
     */
    public Review(Booking booking, int rating, String comment) {
        if (!booking.canBeReviewed()) {
            throw new BusinessException("Chỉ đánh giá được đơn đã trả phòng và chưa đánh giá.");
        }
        if (rating < 1 || rating > 5) {
            throw new BusinessException("Điểm đánh giá phải từ 1 đến 5 sao.");
        }
        this.booking = booking;
        this.rating = rating;
        this.comment = (comment == null || comment.isBlank()) ? null : comment.trim();
        booking.attachReview(this);
    }

    /** Ẩn đánh giá khỏi trang chủ (kiểm duyệt). */
    public void hide() {
        this.hidden = true;
    }

    /** Hiện lại đánh giá đã ẩn. */
    public void show() {
        this.hidden = false;
    }

    /** Dùng khi nạp dữ liệu mẫu. */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về đơn đặt phòng được đánh giá (mỗi đơn tối đa một đánh giá). */
    public Booking getBooking() {
        return booking;
    }

    /** Trả về số sao từ 1 đến 5. */
    public int getRating() {
        return rating;
    }

    /** Trả về nhận xét của khách, có thể để trống. */
    public String getComment() {
        return comment;
    }

    /** Cho biết đánh giá có bị quản lý ẩn khỏi trang chủ không. */
    public boolean isHidden() {
        return hidden;
    }

    /** Trả về thời điểm gửi đánh giá. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
