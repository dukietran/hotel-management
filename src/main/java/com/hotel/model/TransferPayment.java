package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

/** Thanh toán chuyển khoản. */
@Entity
@DiscriminatorValue("TRANSFER")
public class TransferPayment extends Payment {

    /** Mã giao dịch chuyển khoản. */
    @Column(length = 50)
    private String transactionRef;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected TransferPayment() {
    }

    /**
     * Tạo lần thanh toán chuyển khoản; chuỗi rỗng được lưu thành NULL.
     *
     * @param amount số tiền thanh toán
     * @param transactionRef mã giao dịch ngân hàng
     */
    public TransferPayment(BigDecimal amount, String transactionRef) {
        super(amount);
        this.transactionRef = (transactionRef == null || transactionRef.isBlank()) ? null : transactionRef.trim();
    }

    /**
     * Kiểm tra dữ liệu chuyển khoản: bắt buộc có mã giao dịch.
     *
     * @throws BusinessException nếu thiếu mã giao dịch
     */
    @Override
    public void process() {
        if (transactionRef == null) {
            throw new BusinessException("Thanh toán chuyển khoản cần có mã giao dịch.");
        }
    }

    /**
     * Đa hình: phương thức chuyển khoản.
     *
     * @return PaymentMethod.TRANSFER
     */
    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.TRANSFER;
    }

    /**
     * Mô tả chi tiết để in hóa đơn: mã giao dịch.
     *
     * @return chuỗi mô tả
     */
    @Override
    public String getDetail() {
        return "Mã giao dịch " + transactionRef;
    }

    /** Trả về mã giao dịch chuyển khoản. */
    public String getTransactionRef() {
        return transactionRef;
    }
}
