package com.hotel.model;

import java.math.BigDecimal;

/** Không giảm giá (mẫu Null Object): dùng khi đơn không có mã khuyến mãi. */
public class NoDiscount implements DiscountPolicy {

    /**
     * Không giảm giá.
     *
     * @param amount số tiền trước giảm giá
     * @return luôn bằng 0
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return BigDecimal.ZERO;
    }
}
