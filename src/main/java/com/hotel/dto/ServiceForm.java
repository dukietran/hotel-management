package com.hotel.dto;

import java.math.BigDecimal;

/** Form thêm / sửa dịch vụ. */
public class ServiceForm {

    /** Mã dịch vụ trong CSDL; rỗng khi thêm mới. */
    private Long id;

    /** Tên dịch vụ. */
    private String name;

    /** Đơn vị tính. */
    private String unit;

    /** Đơn giá. */
    private BigDecimal unitPrice;

    /** Trả về mã dịch vụ trong CSDL; rỗng khi thêm mới. */
    public Long getId() {
        return id;
    }

    /** Gán mã dịch vụ trong CSDL; rỗng khi thêm mới. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Trả về tên dịch vụ. */
    public String getName() {
        return name;
    }

    /** Gán tên dịch vụ. */
    public void setName(String name) {
        this.name = name;
    }

    /** Trả về đơn vị tính. */
    public String getUnit() {
        return unit;
    }

    /** Gán đơn vị tính. */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /** Trả về đơn giá. */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /** Gán đơn giá. */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
