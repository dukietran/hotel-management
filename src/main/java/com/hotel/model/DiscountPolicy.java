package com.hotel.model;

import java.math.BigDecimal;

/**
 * Chiến lược giảm giá (mẫu Strategy). Hóa đơn chỉ làm việc với interface này,
 * không cần biết loại khuyến mãi cụ thể.
 */
public interface DiscountPolicy {

    /** Trả về số tiền được giảm cho số tiền {@code amount}. */
    BigDecimal calculateDiscount(BigDecimal amount);
}
