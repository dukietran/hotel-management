package com.hotel.model;

/** Vòng đời đơn đặt phòng: PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT (hoặc CANCELLED). */
public enum BookingStatus {
    /** Chờ lễ tân xác nhận (đơn khách tự đặt trực tuyến). */
    PENDING("Chờ xác nhận", "warning"),
    /** Đã xác nhận, chờ ngày nhận phòng. */
    CONFIRMED("Đã xác nhận", "primary"),
    /** Khách đang ở. */
    CHECKED_IN("Đang ở", "success"),
    /** Khách đã trả phòng, đã lập hóa đơn. */
    CHECKED_OUT("Đã trả phòng", "secondary"),
    /** Đơn đã hủy, không giữ phòng. */
    CANCELLED("Đã hủy", "danger");

    /** Tên trạng thái tiếng Việt. */
    private final String label;
    /** Màu nhãn Bootstrap để tô trạng thái trên giao diện. */
    private final String badge;

    /**
     * Tạo hằng kèm nhãn tiếng Việt và thông tin hiển thị.
     *
     * @param label nhãn tiếng Việt hiển thị trên giao diện
     * @param badge màu nhãn Bootstrap (success, danger...)
     */
    BookingStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    /** Trả về tên trạng thái tiếng Việt. */
    public String getLabel() {
        return label;
    }

    /** Trả về màu nhãn Bootstrap để tô trạng thái trên giao diện. */
    public String getBadge() {
        return badge;
    }

    /** Đơn còn hiệu lực giữ phòng (chưa hủy, chưa trả phòng). */
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED || this == CHECKED_IN;
    }
}
