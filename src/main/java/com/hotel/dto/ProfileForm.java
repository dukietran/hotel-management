package com.hotel.dto;

/** Form cập nhật thông tin cá nhân (khách hàng / nhân viên) hoặc lễ tân sửa thông tin khách. */
public class ProfileForm {

    /** Họ và tên. */
    private String fullName;

    /** Email. */
    private String email;

    /** Số điện thoại. */
    private String phone;

    /** Số CCCD/hộ chiếu (chỉ khách hàng). */
    private String idCardNo;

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

    /** Trả về số CCCD/hộ chiếu (chỉ khách hàng). */
    public String getIdCardNo() {
        return idCardNo;
    }

    /** Gán số CCCD/hộ chiếu (chỉ khách hàng). */
    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }
}
