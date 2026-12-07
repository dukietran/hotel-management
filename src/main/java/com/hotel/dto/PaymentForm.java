package com.hotel.dto;

import com.hotel.model.PaymentMethod;
import java.math.BigDecimal;

/** Form ghi nhận một lần thanh toán. */
public class PaymentForm {

    /** Phương thức thanh toán. */
    private PaymentMethod method = PaymentMethod.CASH;

    /** Số tiền thu lần này. */
    private BigDecimal amount;

    /** Tiền khách đưa (tiền mặt). */
    private BigDecimal cashReceived;

    /** 4 số cuối thẻ (thẻ ngân hàng). */
    private String cardLast4;

    /** Mã chuẩn chi (thẻ ngân hàng). */
    private String approvalCode;

    /** Mã giao dịch (chuyển khoản). */
    private String transactionRef;

    /** Trả về phương thức thanh toán. */
    public PaymentMethod getMethod() {
        return method;
    }

    /** Gán phương thức thanh toán. */
    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    /** Trả về số tiền thu lần này. */
    public BigDecimal getAmount() {
        return amount;
    }

    /** Gán số tiền thu lần này. */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /** Trả về tiền khách đưa (tiền mặt). */
    public BigDecimal getCashReceived() {
        return cashReceived;
    }

    /** Gán tiền khách đưa (tiền mặt). */
    public void setCashReceived(BigDecimal cashReceived) {
        this.cashReceived = cashReceived;
    }

    /** Trả về 4 số cuối thẻ (thẻ ngân hàng). */
    public String getCardLast4() {
        return cardLast4;
    }

    /** Gán 4 số cuối thẻ (thẻ ngân hàng). */
    public void setCardLast4(String cardLast4) {
        this.cardLast4 = cardLast4;
    }

    /** Trả về mã chuẩn chi (thẻ ngân hàng). */
    public String getApprovalCode() {
        return approvalCode;
    }

    /** Gán mã chuẩn chi (thẻ ngân hàng). */
    public void setApprovalCode(String approvalCode) {
        this.approvalCode = approvalCode;
    }

    /** Trả về mã giao dịch (chuyển khoản). */
    public String getTransactionRef() {
        return transactionRef;
    }

    /** Gán mã giao dịch (chuyển khoản). */
    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }
}
