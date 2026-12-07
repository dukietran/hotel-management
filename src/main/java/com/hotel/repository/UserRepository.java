package com.hotel.repository;

import com.hotel.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository (tầng truy cập dữ liệu) của bảng users (mọi người dùng: khách hàng, lễ tân, quản lý). Kế thừa
 * JpaRepository nên có sẵn các hàm lưu, tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ
 * tên hàm.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm người dùng theo tên đăng nhập (dùng khi đăng nhập).
     *
     * @param username tên đăng nhập
     * @return người dùng nếu có
     */
    Optional<User> findByUsername(String username);

    /**
     * Kiểm tra tên đăng nhập đã được dùng chưa (khi đăng ký, tạo nhân viên).
     *
     * @param username tên đăng nhập
     * @return true nếu đã có
     */
    boolean existsByUsername(String username);

    /**
     * Tìm người dùng theo email, không phân biệt hoa thường (kiểm tra trùng email).
     *
     * @param email địa chỉ email
     * @return người dùng nếu có
     */
    Optional<User> findByEmailIgnoreCase(String email);
}
