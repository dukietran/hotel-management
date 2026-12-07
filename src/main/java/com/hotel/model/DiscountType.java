package com.hotel.model;

/** Cách giảm giá của chương trình khuyến mãi. */
public enum DiscountType {
    /** Giảm theo phần trăm tổng tiền. */
    PERCENT("Giảm theo %", "info"),
    /** Giảm một số tiền cố định. */
    FIXED_AMOUNT("Giảm số tiền cố định", "info");

    /** Tên cách giảm tiếng Việt. */
    private final String label;
    /** Màu nhãn Bootstrap tương ứng. */
    private final String badge;

    /**
     * Tạo hằng kèm nhãn tiếng Việt và thông tin hiển thị.
     *
     * @param label nhãn tiếng Việt hiển thị trên giao diện
     * @param badge màu nhãn Bootstrap (success, danger...)
     */
    DiscountType(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    /** Trả về tên cách giảm tiếng Việt. */
    public String getLabel() {
        return label;
    }

    /** Trả về màu nhãn Bootstrap tương ứng. */
    public String getBadge() {
        return badge;
    }
}
