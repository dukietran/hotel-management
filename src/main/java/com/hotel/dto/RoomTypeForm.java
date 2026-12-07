package com.hotel.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Form thêm / sửa loại phòng. */
public class RoomTypeForm {

    /** Mã loại phòng trong CSDL; rỗng khi thêm mới. */
    private Long id;

    /** Tên loại phòng. */
    private String name;

    /** Mô tả. */
    private String description;

    /** Giá một đêm. */
    private BigDecimal basePrice;

    /** Số khách tối đa. */
    private int capacity = 2;

    /** Đường dẫn ảnh minh họa. */
    private String imageUrl;

    /** Mã các tiện nghi được tích chọn. */
    private List<Long> amenityIds = new ArrayList<>();

    /** Trả về mã loại phòng trong CSDL; rỗng khi thêm mới. */
    public Long getId() {
        return id;
    }

    /** Gán mã loại phòng trong CSDL; rỗng khi thêm mới. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Trả về tên loại phòng. */
    public String getName() {
        return name;
    }

    /** Gán tên loại phòng. */
    public void setName(String name) {
        this.name = name;
    }

    /** Trả về mô tả. */
    public String getDescription() {
        return description;
    }

    /** Gán mô tả. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Trả về giá một đêm. */
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    /** Gán giá một đêm. */
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    /** Trả về số khách tối đa. */
    public int getCapacity() {
        return capacity;
    }

    /** Gán số khách tối đa. */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    /** Trả về đường dẫn ảnh minh họa. */
    public String getImageUrl() {
        return imageUrl;
    }

    /** Gán đường dẫn ảnh minh họa. */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /** Trả về mã các tiện nghi được tích chọn. */
    public List<Long> getAmenityIds() {
        return amenityIds;
    }

    /** Gán mã các tiện nghi được tích chọn. */
    public void setAmenityIds(List<Long> amenityIds) {
        this.amenityIds = amenityIds;
    }
}
