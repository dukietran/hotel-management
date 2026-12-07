package com.hotel.model;

/** Phương thức thanh toán (cũng là giá trị cột phân biệt của bảng payments). */
public enum PaymentMethod {
    /** Tiền mặt. */
    CASH("Tiền mặt", "success"),
    /** Thẻ ngân hàng (quẹt qua máy POS). */
    CARD("Thẻ ngân hàng", "primary"),
    /** Chuyển khoản ngân hàng. */
    TRANSFER("Chuyển khoản", "info");

    /** Tên phương thức tiếng Việt. */
    private final String label;
    /** Màu nhãn Bootstrap tương ứng. */
    private final String badge;

    /**
     * Tạo hằng kèm nhãn tiếng Việt và thông tin hiển thị.
     *
     * @param label nhãn tiếng Việt hiển thị trên giao diện
     * @param badge màu nhãn Bootstrap (success, danger...)
     */
    PaymentMethod(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    /** Trả về tên phương thức tiếng Việt. */
    public String getLabel() {
        return label;
    }

    /** Trả về màu nhãn Bootstrap tương ứng. */
    public String getBadge() {
        return badge;
    }
}
