package com.hotel.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

/** Quản lý: quản lý danh mục, nhân viên, xem thống kê; được dùng cả chức năng của lễ tân. */
@Entity
@DiscriminatorValue("MANAGER")
public class Manager extends Employee {

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Manager() {
    }

    /**
     * Tạo tài khoản quản lý.
     *
     * @param fullName họ và tên
     * @param phone số điện thoại
     * @param email email
     * @param employeeCode mã nhân viên
     * @param hireDate ngày vào làm
     */
    public Manager(String fullName, String phone, String email, String employeeCode, LocalDate hireDate) {
        super(fullName, phone, email, employeeCode, hireDate);
    }

    /**
     * Đa hình: quản lý có vai trò MANAGER.
     *
     * @return Role.MANAGER
     */
    @Override
    public Role getRole() {
        return Role.MANAGER;
    }
}
