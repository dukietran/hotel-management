package com.hotel.repository;

import com.hotel.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository (tầng truy cập dữ liệu) của bảng users, chỉ các dòng nhân viên (lễ tân, quản lý). Kế thừa JpaRepository
 * nên có sẵn các hàm lưu, tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ tên hàm.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Lấy mọi nhân viên theo thứ tự tạo.
     *
     * @return danh sách nhân viên
     */
    List<Employee> findAllByOrderByIdAsc();

    /**
     * Kiểm tra mã nhân viên đã tồn tại chưa.
     *
     * @param employeeCode mã nhân viên
     * @return true nếu đã có
     */
    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);
}
