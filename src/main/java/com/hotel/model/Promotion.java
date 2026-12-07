package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Chương trình khuyến mãi / mã giảm giá do quản lý tạo. */
@Entity
@Table(name = "promotions")
public class Promotion {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã khuyến mãi khách nhập khi đặt phòng (không trùng, viết hoa), ví dụ GIAM10. */
    @Column(nullable = false, unique = true, length = 30)
    private String code;

    /** Mô tả chương trình. */
    @Column(length = 255)
    private String description;

    /** Cách giảm: theo phần trăm hoặc số tiền cố định. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DiscountType discountType;

    /** Phần trăm (khi PERCENT) hoặc số tiền (khi FIXED_AMOUNT). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    /** Ngày bắt đầu hiệu lực. */
    @Column(nullable = false)
    private LocalDate validFrom;

    /** Ngày hết hiệu lực (vẫn dùng được trong ngày này). */
    @Column(nullable = false)
    private LocalDate validTo;

    /** Mã đang bật hay đã bị quản lý tắt. */
    @Column(nullable = false)
    private boolean active = true;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Promotion() {
    }

    /**
     * Tạo chương trình khuyến mãi sau khi kiểm tra dữ liệu.
     *
     * @param code mã khuyến mãi
     * @param description mô tả
     * @param discountType cách giảm
     * @param discountValue mức giảm (% hoặc số tiền)
     * @param validFrom ngày bắt đầu
     * @param validTo ngày kết thúc
     */
    public Promotion(String code, String description, DiscountType discountType, BigDecimal discountValue,
                     LocalDate validFrom, LocalDate validTo) {
        update(code, description, discountType, discountValue, validFrom, validTo);
    }

    /**
     * Cập nhật khuyến mãi; kiểm tra mã không trống, mức giảm lớn hơn 0, giảm % không quá 100, ngày kết thúc không
     * trước ngày bắt đầu. Mã được đổi sang chữ hoa.
     *
     * @param code mã khuyến mãi
     * @param description mô tả
     * @param discountType cách giảm
     * @param discountValue mức giảm
     * @param validFrom ngày bắt đầu
     * @param validTo ngày kết thúc
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    public void update(String code, String description, DiscountType discountType, BigDecimal discountValue,
                       LocalDate validFrom, LocalDate validTo) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("Mã khuyến mãi không được để trống.");
        }
        if (discountType == null) {
            throw new BusinessException("Hãy chọn cách giảm giá.");
        }
        if (discountValue == null || discountValue.signum() <= 0) {
            throw new BusinessException("Mức giảm phải lớn hơn 0.");
        }
        if (discountType == DiscountType.PERCENT && discountValue.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("Giảm theo phần trăm không được vượt quá 100%.");
        }
        if (validFrom == null || validTo == null || validTo.isBefore(validFrom)) {
            throw new BusinessException("Ngày hết hiệu lực phải sau hoặc bằng ngày bắt đầu.");
        }
        this.code = code.trim().toUpperCase();
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    /**
     * Kiểm tra mã có dùng được vào một ngày: đang bật và ngày nằm trong thời hạn.
     *
     * @param date ngày cần kiểm tra
     * @return true nếu mã còn hiệu lực
     */
    public boolean isValidOn(LocalDate date) {
        return active && !date.isBefore(validFrom) && !date.isAfter(validTo);
    }

    /** Factory Method: tạo chiến lược giảm giá phù hợp với loại khuyến mãi. */
    public DiscountPolicy toPolicy() {
        return switch (discountType) {
            case PERCENT -> new PercentDiscount(discountValue);
            case FIXED_AMOUNT -> new FixedAmountDiscount(discountValue);
        };
    }

    /** Bật hoặc tắt mã khuyến mãi (mã đã dùng chỉ được tắt, không xóa). */
    public void toggleActive() {
        this.active = !this.active;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về mã khuyến mãi khách nhập khi đặt phòng (không trùng, viết hoa), ví dụ GIAM10. */
    public String getCode() {
        return code;
    }

    /** Trả về mô tả chương trình. */
    public String getDescription() {
        return description;
    }

    /** Trả về cách giảm: theo phần trăm hoặc số tiền cố định. */
    public DiscountType getDiscountType() {
        return discountType;
    }

    /** Trả về phần trăm (khi PERCENT) hoặc số tiền (khi FIXED_AMOUNT). */
    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    /** Trả về ngày bắt đầu hiệu lực. */
    public LocalDate getValidFrom() {
        return validFrom;
    }

    /** Trả về ngày hết hiệu lực (vẫn dùng được trong ngày này). */
    public LocalDate getValidTo() {
        return validTo;
    }

    /** Cho biết mã đang bật hay đã bị quản lý tắt. */
    public boolean isActive() {
        return active;
    }
}
