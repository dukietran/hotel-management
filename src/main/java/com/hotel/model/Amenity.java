package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tiện nghi (Wi-Fi, điều hòa, bồn tắm...), dùng chung cho nhiều loại phòng. */
@Entity
@Table(name = "amenities")
public class Amenity {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên tiện nghi (không trùng). */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Amenity() {
    }

    /**
     * Tạo tiện nghi mới.
     *
     * @param name tên tiện nghi
     */
    public Amenity(String name) {
        rename(name);
    }

    /**
     * Đổi tên tiện nghi sau khi kiểm tra không để trống.
     *
     * @param name tên mới
     * @throws BusinessException nếu tên trống
     */
    public void rename(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên tiện nghi không được để trống.");
        }
        this.name = name.trim();
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về tên tiện nghi (không trùng). */
    public String getName() {
        return name;
    }
}
