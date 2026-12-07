package com.hotel.dto;

import com.hotel.model.Role;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Form quản lý tạo tài khoản nhân viên và phân quyền. */
public class EmployeeForm {

    /** Vai trò của tài khoản mới: lễ tân hoặc quản lý. */
    private Role role = Role.RECEPTIONIST;

    /** Tên đăng nhập. */
    private String username;

    /** Mật khẩu ban đầu. */
    private String password;

    /** Họ và tên. */
    private String fullName;

    /** Số điện thoại. */
    private String phone;

    /** Email. */
    private String email;

    /** Mã nhân viên. */
    private String employeeCode;

    /** Ngày vào làm. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hireDate;

    /** Trả về vai trò của tài khoản mới: lễ tân hoặc quản lý. */
    public Role getRole() {
        return role;
    }

    /** Gán vai trò của tài khoản mới: lễ tân hoặc quản lý. */
    public void setRole(Role role) {
        this.role = role;
    }

    /** Trả về tên đăng nhập. */
    public String getUsername() {
        return username;
    }

    /** Gán tên đăng nhập. */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Trả về mật khẩu ban đầu. */
    public String getPassword() {
        return password;
    }

    /** Gán mật khẩu ban đầu. */
    public void setPassword(String password) {
        this.password = password;
    }

    /** Trả về họ và tên. */
    public String getFullName() {
        return fullName;
    }

    /** Gán họ và tên. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Trả về số điện thoại. */
    public String getPhone() {
        return phone;
    }

    /** Gán số điện thoại. */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Trả về email. */
    public String getEmail() {
        return email;
    }

    /** Gán email. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Trả về mã nhân viên. */
    public String getEmployeeCode() {
        return employeeCode;
    }

    /** Gán mã nhân viên. */
    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    /** Trả về ngày vào làm. */
    public LocalDate getHireDate() {
        return hireDate;
    }

    /** Gán ngày vào làm. */
    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }
}
