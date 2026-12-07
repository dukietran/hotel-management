package com.hotel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Chạy toàn bộ câu lệnh trong database/cau-lenh-thong-ke.sql trên CSDL H2 có dữ liệu mẫu,
 * in kết quả ra màn hình và kiểm tra các số liệu cố định (số phòng, loại phòng, tình trạng, vai trò).
 */
@SpringBootTest
class SqlReportQueriesTest {

    /** Công cụ chạy câu SQL trực tiếp trên CSDL H2 của ứng dụng. */
    @Autowired
    private JdbcTemplate jdbc;

    /**
     * Đọc file database/cau-lenh-thong-ke.sql, tách theo dấu chấm phẩy và bỏ các dòng chú thích.
     *
     * @return danh sách câu SQL
     * @throws IOException nếu không đọc được file
     */
    private static List<String> statements() throws IOException {
        String text = Files.readString(Path.of("database", "cau-lenh-thong-ke.sql"), StandardCharsets.UTF_8);
        List<String> result = new ArrayList<>();
        for (String part : text.split(";")) {
            StringBuilder sql = new StringBuilder();
            for (String line : part.split("\\R")) {
                if (!line.trim().startsWith("--")) {
                    sql.append(line).append('\n');
                }
            }
            if (!sql.toString().isBlank()) {
                result.add(sql.toString().trim());
            }
        }
        return result;
    }

    /**
     * Lấy giá trị một ô của dòng kết quả dưới dạng chuỗi.
     *
     * @param row dòng kết quả
     * @param column tên cột
     * @return giá trị dạng chuỗi
     */
    private static String cell(Map<String, Object> row, String column) {
        return String.valueOf(row.get(column));
    }

    /** Kiểm thử: Các câu SQL thống kê chạy được trên H2 và cho đúng số liệu mẫu. */
    @Test
    @DisplayName("Các câu SQL thống kê chạy được trên H2 và cho đúng số liệu mẫu")
    void allStatisticQueriesRun() throws IOException {
        List<String> sqls = statements();
        assertThat(sqls).hasSize(11);
        List<List<Map<String, Object>>> results = new ArrayList<>();
        for (int i = 0; i < sqls.size(); i++) {
            List<Map<String, Object>> rows = jdbc.queryForList(sqls.get(i));
            results.add(rows);
            System.out.println("== Câu " + (i + 1) + " ==");
            rows.forEach(System.out::println);
        }

        // 1. tổng số phòng
        assertThat(cell(results.get(0).get(0), "tong_so_phong")).isEqualTo("12");
        // 2. số phòng theo loại phòng
        assertThat(results.get(1)).extracting(r -> cell(r, "loai_phong") + "=" + cell(r, "so_phong"))
                .containsExactly("Deluxe=4", "Standard=4", "Family=2", "Suite=2");
        // 3. số phòng theo tình trạng lúc vừa nạp dữ liệu mẫu
        assertThat(results.get(2)).extracting(r -> cell(r, "tinh_trang") + "=" + cell(r, "so_phong"))
                .containsExactly("AVAILABLE=8", "OCCUPIED=2", "CLEANING=1", "MAINTENANCE=1");
        // 4. phòng trống đêm nay theo loại phòng
        assertThat(results.get(3)).extracting(r -> cell(r, "loai_phong") + "=" + cell(r, "phong_trong"))
                .containsExactly("Deluxe=3", "Family=2", "Standard=3", "Suite=1");
        // 7. người dùng theo vai trò
        assertThat(results.get(6)).extracting(r -> cell(r, "vai_tro") + "=" + cell(r, "so_nguoi"))
                .containsExactly("MANAGER=1", "RECEPTIONIST=2", "CUSTOMER=9");
        // các câu còn lại phụ thuộc ngày chạy: chỉ cần chạy được và có dữ liệu
        assertThat(results.get(5)).isNotEmpty();
        assertThat(results.get(7)).isNotEmpty();
        assertThat(results.get(8)).hasSize(4);
        assertThat(results.get(9)).isNotEmpty();
        assertThat(results.get(10)).extracting(r -> cell(r, "loai_phong")).containsExactlyInAnyOrder("Deluxe", "Standard");
    }
}
