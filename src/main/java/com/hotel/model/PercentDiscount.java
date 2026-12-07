package com.hotel.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Giảm theo phần trăm. */
public class PercentDiscount implements DiscountPolicy {

    /** Phần trăm được giảm, từ 0 đến 100. */
    private final BigDecimal percent;

    /**
     * Tạo chính sách giảm theo phần trăm.
     *
     * @param percent phần trăm giảm
     */
    public PercentDiscount(BigDecimal percent) {
        this.percent = percent;
    }

    /**
     * Tính số tiền giảm = số tiền × phần trăm / 100, làm tròn đến đồng.
     *
     * @param amount số tiền trước giảm giá
     * @return số tiền được giảm
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.multiply(percent)
                     .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }

    /** Trả về phần trăm được giảm, từ 0 đến 100. */
    public BigDecimal getPercent() {
        return percent;
    }
}
