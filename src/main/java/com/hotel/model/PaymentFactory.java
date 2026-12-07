package com.hotel.model;

import java.math.BigDecimal;

/** Factory: tạo đối tượng Payment phù hợp với phương thức thanh toán. */
public final class PaymentFactory {

    /** Lớp tiện ích chỉ có hàm tĩnh, không cho tạo đối tượng. */
    private PaymentFactory() {
    }

    /**
     * Factory Method: tạo đúng lớp con của Payment theo phương thức thanh toán.
     *
     * @param method phương thức thanh toán
     * @param amount số tiền
     * @param cashReceived tiền khách đưa (tiền mặt)
     * @param cardLast4 4 số cuối thẻ (thẻ)
     * @param approvalCode mã chuẩn chi (thẻ)
     * @param transactionRef mã giao dịch (chuyển khoản)
     * @return đối tượng CashPayment, CardPayment hoặc TransferPayment
     * @throws BusinessException nếu chưa chọn phương thức
     */
    public static Payment create(PaymentMethod method, BigDecimal amount, BigDecimal cashReceived,
                                 String cardLast4, String approvalCode, String transactionRef) {
        if (method == null) {
            throw new BusinessException("Hãy chọn phương thức thanh toán.");
        }
        return switch (method) {
            case CASH -> new CashPayment(amount, cashReceived);
            case CARD -> new CardPayment(amount, cardLast4, approvalCode);
            case TRANSFER -> new TransferPayment(amount, transactionRef);
        };
    }
}
