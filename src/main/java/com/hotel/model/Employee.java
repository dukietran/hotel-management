package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.LocalDate;

/** Lớp trừu tượng: nhân viên khách sạn, gom thông tin nhân sự dùng chung cho lễ tân và quản lý. */
@Entity
public abstract class Employee extends User {

    /** Mã nhân viên (không trùng), ví dụ NV001. */
    @Column(length = 20, unique = true)
    private String employeeCode;

    /** Ngày vào làm. */
    private LocalDate hireDate;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Employee() {
    }

    /**
     * Khởi tạo nhân viên; dùng cho lớp con Receptionist và Manager.
     *
     * @param fullName họ và tên
     * @param phone số điện thoại
     * @param email email
     * @param employeeCode mã nhân viên
     * @param hireDate ngày vào làm
     */
    protected Employee(String fullName, String phone, String email, String employeeCode, LocalDate hireDate) {
        super(fullName, phone);
        updateProfile(fullName, email, phone);
        this.employeeCode = employeeCode;
        this.hireDate = hireDate;
    }

    /** Trả về mã nhân viên (không trùng), ví dụ NV001. */
    public String getEmployeeCode() {
        return employeeCode;
    }

    /** Trả về ngày vào làm. */
    public LocalDate getHireDate() {
        return hireDate;
    }
}
