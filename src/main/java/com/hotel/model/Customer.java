package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.util.ArrayList;
import java.util.List;

/** Khách hàng (actor Khách hàng). Có thể chưa có tài khoản nếu được lễ tân tạo tại quầy. */
@Entity
@DiscriminatorValue("CUSTOMER")
public class Customer extends User {

    /** Số CCCD / hộ chiếu, lễ tân kiểm tra khi nhận phòng. */
    @Column(length = 20, unique = true)
    private String idCardNo;

    /** Các đơn đặt phòng của khách (quan hệ 1-n với Booking). */
    @OneToMany(mappedBy = "customer")
    @OrderBy("checkInDate DESC")
    private List<Booking> bookings = new ArrayList<>();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Customer() {
    }

    /**
     * Tạo khách hàng mới (tự đăng ký hoặc do lễ tân tạo tại quầy).
     *
     * @param fullName họ và tên
     * @param phone số điện thoại
     * @param email email, có thể để trống
     * @param idCardNo số CCCD/hộ chiếu, có thể để trống
     */
    public Customer(String fullName, String phone, String email, String idCardNo) {
        super(fullName, phone);
        updateProfile(fullName, email, phone);
        setIdCardNo(idCardNo);
    }

    /**
     * Đa hình: khách hàng luôn có vai trò CUSTOMER.
     *
     * @return Role.CUSTOMER
     */
    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    /** Khách đã có tài khoản đăng nhập hay chưa. */
    public boolean hasAccount() {
        return getUsername() != null;
    }

    /** Trả về số CCCD / hộ chiếu, lễ tân kiểm tra khi nhận phòng. */
    public String getIdCardNo() {
        return idCardNo;
    }

    /**
     * Gán số CCCD/hộ chiếu; chuỗi rỗng được lưu thành NULL, có khoảng trắng thì cắt bỏ.
     *
     * @param idCardNo số giấy tờ tùy thân
     */
    public void setIdCardNo(String idCardNo) {
        this.idCardNo = (idCardNo == null || idCardNo.isBlank()) ? null : idCardNo.trim();
    }

    /** Trả về các đơn đặt phòng của khách (quan hệ 1-n với Booking). */
    public List<Booking> getBookings() {
        return bookings;
    }
}
