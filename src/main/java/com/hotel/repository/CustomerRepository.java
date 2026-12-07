package com.hotel.repository;

import com.hotel.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository (tầng truy cập dữ liệu) của bảng users, chỉ các dòng khách hàng (user_type = CUSTOMER). Kế thừa
 * JpaRepository nên có sẵn các hàm lưu, tìm theo id, xóa; các hàm khai báo thêm được Spring Data tự sinh câu SQL từ
 * tên hàm.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Tra cứu khách theo họ tên, số điện thoại, CCCD hoặc email. */
    @Query("""
            select c from Customer c
            where lower(c.fullName) like lower(concat('%', :q, '%'))
               or c.phone like concat('%', :q, '%')
               or c.idCardNo like concat('%', :q, '%')
               or lower(c.email) like lower(concat('%', :q, '%'))
            order by c.fullName
            """)
    List<Customer> search(@Param("q") String q);

    /**
     * Lấy mọi khách hàng, sắp theo họ tên.
     *
     * @return danh sách khách hàng
     */
    List<Customer> findAllByOrderByFullNameAsc();

    /**
     * Tìm khách theo số CCCD/hộ chiếu (dùng khi nhận phòng để tránh tạo trùng khách).
     *
     * @param idCardNo số giấy tờ
     * @return khách hàng nếu tìm thấy
     */
    Optional<Customer> findByIdCardNo(String idCardNo);
}
