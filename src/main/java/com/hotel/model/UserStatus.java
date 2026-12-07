package com.hotel.model;

/** Trạng thái tài khoản. */
public enum UserStatus {
    /** Tài khoản đang hoạt động, đăng nhập được. */
    ACTIVE("Đang hoạt động", "success"),
    /** Tài khoản đã bị quản lý khóa, không đăng nhập được. */
    LOCKED("Đã khóa", "danger");

    /** Tên trạng thái tiếng Việt. */
    private final String label;
    /** Màu nhãn Bootstrap tương ứng (success, danger). */
    private final String badge;

    /**
     * Tạo hằng kèm nhãn tiếng Việt và thông tin hiển thị.
     *
     * @param label nhãn tiếng Việt hiển thị trên giao diện
     * @param badge màu nhãn Bootstrap (success, danger...)
     */
    UserStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    /** Trả về tên trạng thái tiếng Việt. */
    public String getLabel() {
        return label;
    }

    /** Trả về màu nhãn Bootstrap tương ứng (success, danger). */
    public String getBadge() {
        return badge;
    }
}
