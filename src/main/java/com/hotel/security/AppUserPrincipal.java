package com.hotel.security;

import com.hotel.model.Role;
import com.hotel.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Thông tin người đang đăng nhập, lưu trong phiên làm việc của Spring Security. */
public class AppUserPrincipal implements UserDetails {

    /** Mã phiên bản dùng khi tuần tự hóa (serialization) đối tượng. */
    private static final long serialVersionUID = 1L;

    /** Mã người dùng. */
    private final Long id;
    /** Tên đăng nhập. */
    private final String username;
    /** Chuỗi băm mật khẩu (BCrypt). */
    private final String password;
    /** Họ tên hiển thị trên thanh menu. */
    private final String fullName;
    /** Vai trò dùng để phân quyền. */
    private final Role role;
    /** Tài khoản còn hoạt động (chưa bị khóa). */
    private final boolean active;

    /**
     * Sao chép thông tin cần thiết từ đối tượng User khi đăng nhập.
     *
     * @param user người dùng đọc từ CSDL
     */
    public AppUserPrincipal(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPasswordHash();
        this.fullName = user.getFullName();
        this.role = user.getRole();          // đa hình: mỗi lớp con trả về vai trò của mình
        this.active = user.isActive();
    }

    /** Trả về mã người dùng. */
    public Long getId() {
        return id;
    }

    /** Trả về họ tên hiển thị trên thanh menu. */
    public String getFullName() {
        return fullName;
    }

    /** Trả về vai trò dùng để phân quyền. */
    public Role getRole() {
        return role;
    }

    /**
     * Quyền của người dùng theo vai trò (ROLE_CUSTOMER, ROLE_RECEPTIONIST, ROLE_MANAGER), dùng trong SecurityConfig.
     *
     * @return danh sách quyền
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.authority()));
    }

    /** Trả về chuỗi băm mật khẩu (BCrypt). */
    @Override
    public String getPassword() {
        return password;
    }

    /** Trả về tên đăng nhập. */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Tài khoản không có hạn sử dụng.
     *
     * @return luôn true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Tài khoản bị quản lý khóa thì không đăng nhập được.
     *
     * @return true nếu tài khoản chưa bị khóa
     */
    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    /**
     * Mật khẩu không có hạn sử dụng.
     *
     * @return luôn true
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Tài khoản luôn được bật; việc khóa xử lý ở isAccountNonLocked().
     *
     * @return luôn true
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
