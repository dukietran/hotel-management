package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Dịch vụ khách sạn cung cấp (ăn sáng, giặt ủi, minibar...).
 * Đặt tên ExtraService để không trùng với hậu tố *Service của tầng xử lý.
 */
@Entity
@Table(name = "services")
public class ExtraService {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên dịch vụ (không trùng). */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /** Đơn vị tính: suất, kg, chai, lượt... */
    @Column(nullable = false, length = 20)
    private String unit;

    /** Đơn giá hiện hành. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /** Dịch vụ còn đang bán hay đã ngừng. */
    @Column(nullable = false)
    private boolean active = true;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected ExtraService() {
    }

    /**
     * Tạo dịch vụ mới.
     *
     * @param name tên dịch vụ
     * @param unit đơn vị tính (suất, kg, lượt...)
     * @param unitPrice đơn giá
     */
    public ExtraService(String name, String unit, BigDecimal unitPrice) {
        update(name, unit, unitPrice);
    }

    /**
     * Cập nhật dịch vụ; kiểm tra tên và đơn vị tính không trống, đơn giá không âm.
     *
     * @param name tên dịch vụ
     * @param unit đơn vị tính
     * @param unitPrice đơn giá
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    public void update(String name, String unit, BigDecimal unitPrice) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên dịch vụ không được để trống.");
        }
        if (unit == null || unit.isBlank()) {
            throw new BusinessException("Đơn vị tính không được để trống.");
        }
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new BusinessException("Đơn giá phải lớn hơn hoặc bằng 0.");
        }
        this.name = name.trim();
        this.unit = unit.trim();
        this.unitPrice = unitPrice;
    }

    /** Ngừng bán hoặc mở bán lại dịch vụ (dịch vụ đã có khách dùng chỉ được ngừng, không xóa). */
    public void toggleActive() {
        this.active = !this.active;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về tên dịch vụ (không trùng). */
    public String getName() {
        return name;
    }

    /** Trả về đơn vị tính: suất, kg, chai, lượt. */
    public String getUnit() {
        return unit;
    }

    /** Trả về đơn giá hiện hành. */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /** Cho biết dịch vụ còn đang bán hay đã ngừng. */
    public boolean isActive() {
        return active;
    }
}
