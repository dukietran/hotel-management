package com.hotel.model;

/** Trạng thái thanh toán của hóa đơn. */
public enum InvoiceStatus {
    /** Chưa thu đồng nào. */
    UNPAID("Chưa thanh toán", "danger"),
    /** Đã thu một phần. */
    PARTIALLY_PAID("Thanh toán một phần", "warning"),
    /** Đã thu đủ. */
    PAID("Đã thanh toán", "success");

    /** Tên trạng thái tiếng Việt. */
    private final String label;
    /** Màu nhãn Bootstrap tương ứng. */
    private final String badge;

    /**
     * Tạo hằng kèm nhãn tiếng Việt và thông tin hiển thị.
     *
     * @param label nhãn tiếng Việt hiển thị trên giao diện
     * @param badge màu nhãn Bootstrap (success, danger...)
     */
    InvoiceStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    /** Trả về tên trạng thái tiếng Việt. */
    public String getLabel() {
        return label;
    }

    /** Trả về màu nhãn Bootstrap tương ứng. */
    public String getBadge() {
        return badge;
    }
}
