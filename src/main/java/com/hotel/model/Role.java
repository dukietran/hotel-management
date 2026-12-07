package com.hotel.model;

/** Vai trò người dùng, dùng để phân quyền và chọn trang chủ sau khi đăng nhập. */
public enum Role {
    /** Khách hàng; sau khi đăng nhập về trang chủ. */
    CUSTOMER("Khách hàng", "/"),
    /** Lễ tân; sau khi đăng nhập về trang tổng quan /staff. */
    RECEPTIONIST("Lễ tân", "/staff"),
    /** Quản lý; sau khi đăng nhập về trang báo cáo /admin/reports. */
    MANAGER("Quản lý", "/admin/reports");

    /** Tên vai trò tiếng Việt hiển thị trên giao diện. */
    private final String label;
    /** Trang mở ra sau khi đăng nhập. */
    private final String homeUrl;

    /**
     * Tạo hằng vai trò.
     *
     * @param label tên tiếng Việt
     * @param homeUrl trang chủ của vai trò
     */
    Role(String label, String homeUrl) {
        this.label = label;
        this.homeUrl = homeUrl;
    }

    /** Trả về tên vai trò tiếng Việt hiển thị trên giao diện. */
    public String getLabel() {
        return label;
    }

    /** Trả về trang mở ra sau khi đăng nhập. */
    public String getHomeUrl() {
        return homeUrl;
    }

    /** Tên quyền theo quy ước của Spring Security, ví dụ ROLE_MANAGER. */
    public String authority() {
        return "ROLE_" + name();
    }
}
