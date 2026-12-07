package com.hotel.security;

import com.hotel.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nạp người dùng từ bảng users để Spring Security kiểm tra đăng nhập. */
@Service
public class AppUserDetailsService implements UserDetailsService {

    /** Truy cập bảng users (mọi người dùng). */
    private final UserRepository userRepository;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param userRepository truy cập bảng users (mọi người dùng)
     */
    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Spring Security gọi khi người dùng đăng nhập: tìm tài khoản theo tên đăng nhập rồi bọc thành AppUserPrincipal
     * để so mật khẩu.
     *
     * @param username tên đăng nhập người dùng nhập
     * @return thông tin đăng nhập của người dùng
     * @throws UsernameNotFoundException nếu không có tài khoản
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(AppUserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản " + username));
    }
}
