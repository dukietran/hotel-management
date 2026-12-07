package com.hotel.model;

import java.math.BigDecimal;

/** Giảm một số tiền cố định, không giảm quá số tiền phải trả. */
public class FixedAmountDiscount implements DiscountPolicy {

    /** Số tiền giảm cố định. */
    private final BigDecimal fixedAmount;

    /**
     * Tạo chính sách giảm một số tiền cố định.
     *
     * @param fixedAmount số tiền giảm
     */
    public FixedAmountDiscount(BigDecimal fixedAmount) {
        this.fixedAmount = fixedAmount;
    }

    /**
     * Giảm đúng số tiền cố định nhưng không vượt quá số tiền phải trả.
     *
     * @param amount số tiền trước giảm giá
     * @return số tiền được giảm
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return fixedAmount.min(amount);
    }
}
