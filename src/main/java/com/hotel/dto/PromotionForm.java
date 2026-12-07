package com.hotel.dto;

import com.hotel.model.DiscountType;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Form thêm / sửa khuyến mãi. */
public class PromotionForm {

    /** Mã khuyến mãi trong CSDL; rỗng khi thêm mới. */
    private Long id;

    /** Mã khuyến mãi khách nhập. */
    private String code;

    /** Mô tả. */
    private String description;

    /** Cách giảm: theo % hoặc số tiền. */
    private DiscountType discountType = DiscountType.PERCENT;

    /** Mức giảm. */
    private BigDecimal discountValue;

    /** Ngày bắt đầu hiệu lực. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validFrom;

    /** Ngày hết hiệu lực. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validTo;

    /** Trả về mã khuyến mãi trong CSDL; rỗng khi thêm mới. */
    public Long getId() {
        return id;
    }

    /** Gán mã khuyến mãi trong CSDL; rỗng khi thêm mới. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Trả về mã khuyến mãi khách nhập. */
    public String getCode() {
        return code;
    }

    /** Gán mã khuyến mãi khách nhập. */
    public void setCode(String code) {
        this.code = code;
    }

    /** Trả về mô tả. */
    public String getDescription() {
        return description;
    }

    /** Gán mô tả. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Trả về cách giảm: theo % hoặc số tiền. */
    public DiscountType getDiscountType() {
        return discountType;
    }

    /** Gán cách giảm: theo % hoặc số tiền. */
    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    /** Trả về mức giảm. */
    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    /** Gán mức giảm. */
    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    /** Trả về ngày bắt đầu hiệu lực. */
    public LocalDate getValidFrom() {
        return validFrom;
    }

    /** Gán ngày bắt đầu hiệu lực. */
    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    /** Trả về ngày hết hiệu lực. */
    public LocalDate getValidTo() {
        return validTo;
    }

    /** Gán ngày hết hiệu lực. */
    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }
}
