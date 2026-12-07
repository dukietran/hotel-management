package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Loại phòng (Standard, Deluxe, Suite...): giá cơ bản, sức chứa, mô tả, ảnh, tiện nghi. */
@Entity
@Table(name = "room_types")
public class RoomType {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên loại phòng (không trùng), ví dụ Deluxe. */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    /** Mô tả loại phòng. */
    @Column(length = 2000)
    private String description;

    /** Giá một đêm. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice;

    /** Số khách tối đa. */
    @Column(nullable = false)
    private int capacity;

    /** Đường dẫn ảnh minh họa. */
    @Column(length = 255)
    private String imageUrl;

    /** Các tiện nghi của loại phòng (quan hệ n-n qua bảng room_type_amenities). */
    @ManyToMany
    @JoinTable(name = "room_type_amenities",
            joinColumns = @JoinColumn(name = "room_type_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id"))
    @OrderBy("name ASC")
    private Set<Amenity> amenities = new LinkedHashSet<>();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected RoomType() {
    }

    /**
     * Tạo loại phòng mới sau khi kiểm tra dữ liệu.
     *
     * @param name tên loại phòng
     * @param description mô tả
     * @param basePrice giá một đêm
     * @param capacity số khách tối đa
     * @param imageUrl đường dẫn ảnh
     */
    public RoomType(String name, String description, BigDecimal basePrice, int capacity, String imageUrl) {
        update(name, description, basePrice, capacity, imageUrl);
    }

    /**
     * Cập nhật thông tin loại phòng; kiểm tra tên không trống, giá không âm, sức chứa lớn hơn 0.
     *
     * @param name tên loại phòng
     * @param description mô tả
     * @param basePrice giá một đêm
     * @param capacity số khách tối đa
     * @param imageUrl đường dẫn ảnh
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    public void update(String name, String description, BigDecimal basePrice, int capacity, String imageUrl) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên loại phòng không được để trống.");
        }
        if (basePrice == null || basePrice.signum() < 0) {
            throw new BusinessException("Giá phòng phải lớn hơn hoặc bằng 0.");
        }
        if (capacity <= 0) {
            throw new BusinessException("Sức chứa phải lớn hơn 0.");
        }
        this.name = name.trim();
        this.description = description;
        this.basePrice = basePrice;
        this.capacity = capacity;
        this.imageUrl = (imageUrl == null || imageUrl.isBlank()) ? null : imageUrl.trim();
    }

    /**
     * Kiểm tra loại phòng có đủ chỗ cho số khách hay không.
     *
     * @param guests số khách
     * @return true nếu số khách không vượt sức chứa
     */
    public boolean canAccommodate(int guests) {
        return guests <= capacity;
    }

    /**
     * Thêm một tiện nghi cho loại phòng.
     *
     * @param amenity tiện nghi cần thêm
     */
    public void addAmenity(Amenity amenity) {
        amenities.add(amenity);
    }

    /**
     * Bỏ một tiện nghi khỏi loại phòng.
     *
     * @param amenity tiện nghi cần bỏ
     */
    public void removeAmenity(Amenity amenity) {
        amenities.remove(amenity);
    }

    /**
     * Thay toàn bộ danh sách tiện nghi (dùng khi quản lý lưu form loại phòng).
     *
     * @param newAmenities danh sách tiện nghi mới
     */
    public void replaceAmenities(Collection<Amenity> newAmenities) {
        amenities.clear();
        amenities.addAll(newAmenities);
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về tên loại phòng (không trùng), ví dụ Deluxe. */
    public String getName() {
        return name;
    }

    /** Trả về mô tả loại phòng. */
    public String getDescription() {
        return description;
    }

    /** Trả về giá một đêm. */
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    /** Trả về số khách tối đa. */
    public int getCapacity() {
        return capacity;
    }

    /** Trả về đường dẫn ảnh minh họa. */
    public String getImageUrl() {
        return imageUrl;
    }

    /** Trả về các tiện nghi của loại phòng (quan hệ n-n qua bảng room_type_amenities). */
    public Set<Amenity> getAmenities() {
        return amenities;
    }
}
