package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

/** Thanh toán bằng thẻ ngân hàng. */
@Entity
@DiscriminatorValue("CARD")
public class CardPayment extends Payment {

    /** 4 số cuối của thẻ, có thể để trống. */
    @Column(length = 4)
    private String cardLast4;

    /** Mã chuẩn chi in trên hóa đơn của máy POS. */
    @Column(length = 20)
    private String approvalCode;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected CardPayment() {
    }

    /**
     * Tạo lần thanh toán bằng thẻ; chuỗi rỗng được lưu thành NULL.
     *
     * @param amount số tiền thanh toán
     * @param cardLast4 4 số cuối của thẻ
     * @param approvalCode mã chuẩn chi của máy POS
     */
    public CardPayment(BigDecimal amount, String cardLast4, String approvalCode) {
        super(amount);
        this.cardLast4 = (cardLast4 == null || cardLast4.isBlank()) ? null : cardLast4.trim();
        this.approvalCode = (approvalCode == null || approvalCode.isBlank()) ? null : approvalCode.trim();
    }

    /**
     * Kiểm tra dữ liệu thanh toán thẻ: bắt buộc có mã chuẩn chi; 4 số cuối nếu có phải đúng 4 chữ số.
     *
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    @Override
    public void process() {
        if (approvalCode == null) {
            throw new BusinessException("Thanh toán thẻ cần có mã chuẩn chi.");
        }
        if (cardLast4 != null && !cardLast4.matches("\\d{4}")) {
            throw new BusinessException("4 số cuối thẻ phải gồm đúng 4 chữ số.");
        }
    }

    /**
     * Đa hình: phương thức thẻ ngân hàng.
     *
     * @return PaymentMethod.CARD
     */
    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CARD;
    }

    /**
     * Mô tả chi tiết để in hóa đơn: 4 số cuối thẻ và mã chuẩn chi.
     *
     * @return chuỗi mô tả
     */
    @Override
    public String getDetail() {
        return (cardLast4 != null ? "Thẻ ****" + cardLast4 + ", " : "") + "mã chuẩn chi " + approvalCode;
    }

    /** Trả về 4 số cuối của thẻ, có thể để trống. */
    public String getCardLast4() {
        return cardLast4;
    }

    /** Trả về mã chuẩn chi in trên hóa đơn của máy POS. */
    public String getApprovalCode() {
        return approvalCode;
    }
}
