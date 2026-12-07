package com.hotel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi động ứng dụng Website quản lý và đặt phòng khách sạn.
 * Sau khi chạy, mở trình duyệt tại http://localhost:8080
 */
@SpringBootApplication
public class HotelManagementApplication {

    /**
     * Hàm main: khởi động Spring Boot (máy chủ web Tomcat nhúng, kết nối CSDL, nạp dữ liệu mẫu).
     *
     * @param args tham số dòng lệnh, ví dụ --spring.profiles.active=mysql
     */
    public static void main(String[] args) {
        SpringApplication.run(HotelManagementApplication.class, args);
    }
}
