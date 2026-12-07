package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

/** Thanh toán tiền mặt. */
@Entity
@DiscriminatorValue("CASH")
public class CashPayment extends Payment {

    /** Tiền khách đưa. */
    @Column(precision = 12, scale = 2)
    private BigDecimal cashReceived;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected CashPayment() {
    }

    /**
     * Tạo lần thanh toán tiền mặt.
     *
     * @param amount số tiền cần thanh toán
     * @param cashReceived số tiền khách đưa
     */
    public CashPayment(BigDecimal amount, BigDecimal cashReceived) {
        super(amount);
        this.cashReceived = cashReceived;
    }

    /**
     * Kiểm tra dữ liệu thanh toán tiền mặt: phải nhập tiền khách đưa và không nhỏ hơn số tiền cần thanh toán.
     *
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    @Override
    public void process() {
        if (cashReceived == null) {
            throw new BusinessException("Hãy nhập số tiền khách đưa.");
        }
        if (cashReceived.compareTo(getAmount()) < 0) {
            throw new BusinessException("Tiền khách đưa nhỏ hơn số tiền cần thanh toán.");
        }
    }

    /**
     * Đa hình: phương thức tiền mặt.
     *
     * @return PaymentMethod.CASH
     */
    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CASH;
    }

    /** Tiền thừa trả lại khách. */
    public BigDecimal getChange() {
        return cashReceived == null ? BigDecimal.ZERO : cashReceived.subtract(getAmount());
    }

    /**
     * Mô tả chi tiết để in hóa đơn: tiền khách đưa và tiền trả lại.
     *
     * @return chuỗi mô tả
     */
    @Override
    public String getDetail() {
        return "Khách đưa " + MoneyText.format(cashReceived) + ", trả lại " + MoneyText.format(getChange());
    }

    /** Trả về tiền khách đưa. */
    public BigDecimal getCashReceived() {
        return cashReceived;
    }
}
