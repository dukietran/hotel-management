package com.hotel.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

/** Lễ tân: xử lý đặt phòng, nhận/trả phòng, ghi nhận dịch vụ, thu tiền. */
@Entity
@DiscriminatorValue("RECEPTIONIST")
public class Receptionist extends Employee {

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Receptionist() {
    }

    /**
     * Tạo tài khoản lễ tân.
     *
     * @param fullName họ và tên
     * @param phone số điện thoại
     * @param email email
     * @param employeeCode mã nhân viên
     * @param hireDate ngày vào làm
     */
    public Receptionist(String fullName, String phone, String email, String employeeCode, LocalDate hireDate) {
        super(fullName, phone, email, employeeCode, hireDate);
    }

    /**
     * Đa hình: lễ tân có vai trò RECEPTIONIST.
     *
     * @return Role.RECEPTIONIST
     */
    @Override
    public Role getRole() {
        return Role.RECEPTIONIST;
    }
}
