package com.hotel.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Định dạng số tiền theo kiểu Việt Nam, ví dụ 1.200.000 đ. */
public final class MoneyText {

    /** Lớp tiện ích chỉ có hàm tĩnh, không cho tạo đối tượng. */
    private MoneyText() {
    }

    /**
     * Định dạng số tiền kiểu Việt Nam, dấu chấm ngăn cách hàng nghìn, ví dụ 1.200.000 đ.
     *
     * @param amount số tiền, NULL được hiểu là 0
     * @return chuỗi số tiền
     */
    public static String format(BigDecimal amount) {
        if (amount == null) {
            return "0 đ";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(amount.setScale(0, RoundingMode.HALF_UP)) + " đ";
    }
}
