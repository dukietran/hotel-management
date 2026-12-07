package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Lớp trừu tượng: người dùng hệ thống (khách hàng, lễ tân, quản lý).
 * Cả cây kế thừa được lưu chung bảng users, phân biệt bằng cột user_type (SINGLE_TABLE).
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class User {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** NULL với khách hàng do lễ tân tạo tại quầy (chưa có tài khoản đăng nhập). */
    @Column(length = 50, unique = true)
    private String username;

    /** Mật khẩu đã băm bằng BCrypt, không bao giờ lưu mật khẩu gốc. */
    @Column(length = 100)
    private String passwordHash;

    /** Họ và tên. */
    @Column(nullable = false, length = 100)
    private String fullName;

    /** Địa chỉ email (không bắt buộc, không trùng). */
    @Column(length = 100, unique = true)
    private String email;

    /** Số điện thoại. */
    @Column(nullable = false, length = 15)
    private String phone;

    /** Trạng thái tài khoản: đang hoạt động hoặc bị khóa. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    /** Thời điểm tạo tài khoản. */
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected User() {
    }

    /**
     * Khởi tạo người dùng với các thông tin bắt buộc; dùng cho các lớp con.
     *
     * @param fullName họ và tên
     * @param phone số điện thoại
     */
    protected User(String fullName, String phone) {
        this.fullName = fullName;
        this.phone = phone;
    }

    /** Mỗi lớp con tự trả về vai trò của mình (đa hình), dùng để phân quyền. */
    public abstract Role getRole();

    /**
     * Cho biết tài khoản còn hoạt động (chưa bị khóa).
     *
     * @return true nếu trạng thái là ACTIVE
     */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    /** Khóa tài khoản: người dùng không đăng nhập được nữa. */
    public void lock() {
        this.status = UserStatus.LOCKED;
    }

    /** Mở khóa tài khoản, cho phép đăng nhập lại. */
    public void unlock() {
        this.status = UserStatus.ACTIVE;
    }

    /**
     * Cập nhật thông tin cá nhân sau khi kiểm tra hợp lệ (họ tên, số điện thoại không được để trống).
     *
     * @param fullName họ và tên mới
     * @param email email mới, để trống thì lưu NULL
     * @param phone số điện thoại mới
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    public void updateProfile(String fullName, String email, String phone) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessException("Họ tên không được để trống.");
        }
        if (phone == null || phone.isBlank()) {
            throw new BusinessException("Số điện thoại không được để trống.");
        }
        this.fullName = fullName.trim();
        this.email = (email == null || email.isBlank()) ? null : email.trim();
        this.phone = phone.trim();
    }

    /** Gán tài khoản đăng nhập (mật khẩu truyền vào đã được băm). */
    public void setAccount(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /**
     * Thay chuỗi băm mật khẩu (mật khẩu đã được mã hóa BCrypt ở tầng service).
     *
     * @param newPasswordHash chuỗi băm mới
     */
    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về NULL với khách hàng do lễ tân tạo tại quầy (chưa có tài khoản đăng nhập). */
    public String getUsername() {
        return username;
    }

    /** Trả về mật khẩu đã băm bằng BCrypt, không bao giờ lưu mật khẩu gốc. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Trả về họ và tên. */
    public String getFullName() {
        return fullName;
    }

    /** Trả về địa chỉ email (không bắt buộc, không trùng). */
    public String getEmail() {
        return email;
    }

    /** Trả về số điện thoại. */
    public String getPhone() {
        return phone;
    }

    /** Trả về trạng thái tài khoản: đang hoạt động hoặc bị khóa. */
    public UserStatus getStatus() {
        return status;
    }

    /** Trả về thời điểm tạo tài khoản. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
