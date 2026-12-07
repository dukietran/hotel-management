package com.hotel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Form đăng ký tài khoản khách hàng. */
public class RegisterForm {

    /** Tên đăng nhập. */
    @NotBlank(message = "Hãy nhập tên đăng nhập")
    @Pattern(regexp = "^[a-zA-Z0-9_.]{4,50}$", message = "Tên đăng nhập 4-50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm, gạch dưới")
    private String username;

    /** Mật khẩu. */
    @Size(min = 6, max = 64, message = "Mật khẩu từ 6 đến 64 ký tự")
    private String password;

    /** Nhập lại mật khẩu. */
    @NotBlank(message = "Hãy nhập lại mật khẩu")
    private String confirmPassword;

    /** Họ và tên. */
    @NotBlank(message = "Hãy nhập họ tên")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String fullName;

    /** Email. */
    @NotBlank(message = "Hãy nhập email")
    @Email(message = "Email không hợp lệ")
    private String email;

    /** Số điện thoại. */
    @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại gồm 10-11 chữ số, bắt đầu bằng 0")
    private String phone;

    /** Số CCCD/hộ chiếu, có thể bổ sung khi nhận phòng. */
    private String idCardNo;

    /** Trả về tên đăng nhập. */
    public String getUsername() {
        return username;
    }

    /** Gán tên đăng nhập. */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Trả về mật khẩu. */
    public String getPassword() {
        return password;
    }

    /** Gán mật khẩu. */
    public void setPassword(String password) {
        this.password = password;
    }

    /** Trả về nhập lại mật khẩu. */
    public String getConfirmPassword() {
        return confirmPassword;
    }

    /** Gán nhập lại mật khẩu. */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    /** Trả về họ và tên. */
    public String getFullName() {
        return fullName;
    }

    /** Gán họ và tên. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Trả về email. */
    public String getEmail() {
        return email;
    }

    /** Gán email. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Trả về số điện thoại. */
    public String getPhone() {
        return phone;
    }

    /** Gán số điện thoại. */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Trả về số CCCD/hộ chiếu, có thể bổ sung khi nhận phòng. */
    public String getIdCardNo() {
        return idCardNo;
    }

    /** Gán số CCCD/hộ chiếu, có thể bổ sung khi nhận phòng. */
    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }
}
