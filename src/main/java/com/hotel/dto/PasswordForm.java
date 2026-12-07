package com.hotel.dto;

/** Form đổi mật khẩu. */
public class PasswordForm {

    /** Mật khẩu hiện tại. */
    private String currentPassword;

    /** Mật khẩu mới. */
    private String newPassword;

    /** Nhập lại mật khẩu mới. */
    private String confirmPassword;

    /** Trả về mật khẩu hiện tại. */
    public String getCurrentPassword() {
        return currentPassword;
    }

    /** Gán mật khẩu hiện tại. */
    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    /** Trả về mật khẩu mới. */
    public String getNewPassword() {
        return newPassword;
    }

    /** Gán mật khẩu mới. */
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    /** Trả về nhập lại mật khẩu mới. */
    public String getConfirmPassword() {
        return confirmPassword;
    }

    /** Gán nhập lại mật khẩu mới. */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
