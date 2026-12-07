package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Một lần khách sử dụng dịch vụ trong thời gian lưu trú; chốt đơn giá lúc sử dụng. */
@Entity
@Table(name = "service_usages")
public class ServiceUsage {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Đơn đặt phòng có lần sử dụng này. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    /** Dịch vụ được dùng. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "service_id")
    private ExtraService service;

    /** Số lượng. */
    @Column(nullable = false)
    private int quantity;

    /** Đơn giá chốt lúc sử dụng. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /** Thời điểm sử dụng. */
    @Column(nullable = false)
    private LocalDateTime usedAt = LocalDateTime.now();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected ServiceUsage() {
    }

    /**
     * Ghi nhận một lần dùng dịch vụ và chốt đơn giá hiện hành; chỉ Booking gọi.
     *
     * @param booking đơn đặt phòng
     * @param service dịch vụ
     * @param quantity số lượng, lớn hơn 0
     * @throws BusinessException nếu số lượng không hợp lệ
     */
    ServiceUsage(Booking booking, ExtraService service, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Số lượng phải lớn hơn 0.");
        }
        this.booking = booking;
        this.service = service;
        this.quantity = quantity;
        this.unitPrice = service.getUnitPrice();
    }

    /**
     * Tính thành tiền của lần dùng dịch vụ.
     *
     * @return đơn giá × số lượng
     */
    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    /** Dùng khi nạp dữ liệu mẫu. */
    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về đơn đặt phòng có lần sử dụng này. */
    public Booking getBooking() {
        return booking;
    }

    /** Trả về dịch vụ được dùng. */
    public ExtraService getService() {
        return service;
    }

    /** Trả về số lượng. */
    public int getQuantity() {
        return quantity;
    }

    /** Trả về đơn giá chốt lúc sử dụng. */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /** Trả về thời điểm sử dụng. */
    public LocalDateTime getUsedAt() {
        return usedAt;
    }
}
