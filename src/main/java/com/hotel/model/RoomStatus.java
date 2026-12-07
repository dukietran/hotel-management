package com.hotel.model;

/** Tình trạng vật lý của phòng. */
public enum RoomStatus {
    /** Sẵn sàng đón khách. */
    AVAILABLE("Sẵn sàng", "success"),
    /** Đang có khách ở. */
    OCCUPIED("Có khách", "danger"),
    /** Khách vừa trả phòng, đang dọn. */
    CLEANING("Đang dọn", "warning"),
    /** Bảo trì, tạm ngừng cho thuê. */
    MAINTENANCE("Bảo trì", "secondary");

    /** Tên tình trạng tiếng Việt. */
    private final String label;
    /** Màu nhãn Bootstrap (success, danger, warning, secondary). */
    private final String badge;

    /**
     * Tạo hằng kèm nhãn tiếng Việt và thông tin hiển thị.
     *
     * @param label nhãn tiếng Việt hiển thị trên giao diện
     * @param badge màu nhãn Bootstrap (success, danger...)
     */
    RoomStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    /** Trả về tên tình trạng tiếng Việt. */
    public String getLabel() {
        return label;
    }

    /** Trả về màu nhãn Bootstrap (success, danger, warning, secondary). */
    public String getBadge() {
        return badge;
    }
}
