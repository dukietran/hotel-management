package com.hotel.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

/** Dữ liệu khách nhập trên form đặt phòng (DTO giữa tầng Controller và Service). */
public class BookingForm {

    /** Mã các phòng khách chọn. */
    private List<Long> roomIds = new ArrayList<>();

    /** Ngày nhận phòng. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkInDate;

    /** Ngày trả phòng. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkOutDate;

    /** Số khách. */
    private int numGuests = 1;

    /** Mã khuyến mãi khách nhập, có thể để trống. */
    private String promotionCode;

    /** Trả về mã các phòng khách chọn. */
    public List<Long> getRoomIds() {
        return roomIds;
    }

    /** Gán mã các phòng khách chọn. */
    public void setRoomIds(List<Long> roomIds) {
        this.roomIds = roomIds;
    }

    /** Trả về ngày nhận phòng. */
    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    /** Gán ngày nhận phòng. */
    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    /** Trả về ngày trả phòng. */
    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    /** Gán ngày trả phòng. */
    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    /** Trả về số khách. */
    public int getNumGuests() {
        return numGuests;
    }

    /** Gán số khách. */
    public void setNumGuests(int numGuests) {
        this.numGuests = numGuests;
    }

    /** Trả về mã khuyến mãi khách nhập, có thể để trống. */
    public String getPromotionCode() {
        return promotionCode;
    }

    /** Gán mã khuyến mãi khách nhập, có thể để trống. */
    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode;
    }
}
