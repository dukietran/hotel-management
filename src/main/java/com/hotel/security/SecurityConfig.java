package com.hotel.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

/** Phân quyền theo vai trò: công khai, khách hàng, lễ tân (và quản lý), quản lý. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Khai báo chuỗi bộ lọc bảo mật: trang nào công khai, trang nào cần vai trò nào, trang đăng nhập/đăng xuất, trang
     * lỗi 403 và cách dùng H2 Console.
     *
     * @param http đối tượng cấu hình bảo mật HTTP của Spring
     * @param successHandler bộ xử lý chuyển trang sau khi đăng nhập
     * @return chuỗi bộ lọc bảo mật
     * @throws Exception lỗi cấu hình
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, RoleBasedSuccessHandler successHandler)
            throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(antMatcher("/"), antMatcher("/rooms/search"), antMatcher("/room-types/**"),
                        antMatcher("/register"), antMatcher("/login"), antMatcher("/error"),
                        antMatcher("/css/**"), antMatcher("/js/**"), antMatcher("/images/**"),
                        antMatcher("/webjars/**"), antMatcher("/favicon.ico")).permitAll()
                .requestMatchers(antMatcher("/h2-console/**")).hasRole("MANAGER")
                .requestMatchers(antMatcher("/booking/**"), antMatcher("/my/**")).hasRole("CUSTOMER")
                .requestMatchers(antMatcher("/staff/**")).hasAnyRole("RECEPTIONIST", "MANAGER")
                .requestMatchers(antMatcher("/admin/**")).hasRole("MANAGER")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(successHandler)
                .failureHandler((request, response, exception) ->
                        response.sendRedirect(request.getContextPath()
                                + (exception instanceof LockedException ? "/login?locked" : "/login?error")))
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout")
                .permitAll())
            .csrf(csrf -> csrf.ignoringRequestMatchers(antMatcher("/h2-console/**")))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    /**
     * Bộ mã hóa mật khẩu BCrypt: mật khẩu chỉ lưu dạng chuỗi băm, không lưu bản gốc.
     *
     * @return bộ mã hóa BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
