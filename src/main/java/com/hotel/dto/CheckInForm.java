package com.hotel.dto;

import java.util.ArrayList;
import java.util.List;

/** Form nhận phòng: xác nhận giấy tờ và (tùy chọn) đổi phòng cho từng dòng phòng. */
public class CheckInForm {

    /** Số CCCD/hộ chiếu lễ tân đối chiếu khi nhận phòng. */
    private String idCardNo;

    /** Mã các dòng phòng của đơn, theo đúng thứ tự trên form. */
    private List<Long> bookingRoomIds = new ArrayList<>();

    /** Phòng được chọn cho từng dòng phòng (khác phòng cũ nghĩa là đổi phòng). */
    private List<Long> roomIds = new ArrayList<>();

    /** Trả về số CCCD/hộ chiếu lễ tân đối chiếu khi nhận phòng. */
    public String getIdCardNo() {
        return idCardNo;
    }

    /** Gán số CCCD/hộ chiếu lễ tân đối chiếu khi nhận phòng. */
    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    /** Trả về mã các dòng phòng của đơn, theo đúng thứ tự trên form. */
    public List<Long> getBookingRoomIds() {
        return bookingRoomIds;
    }

    /** Gán mã các dòng phòng của đơn, theo đúng thứ tự trên form. */
    public void setBookingRoomIds(List<Long> bookingRoomIds) {
        this.bookingRoomIds = bookingRoomIds;
    }

    /** Trả về phòng được chọn cho từng dòng phòng (khác phòng cũ nghĩa là đổi phòng). */
    public List<Long> getRoomIds() {
        return roomIds;
    }

    /** Gán phòng được chọn cho từng dòng phòng (khác phòng cũ nghĩa là đổi phòng). */
    public void setRoomIds(List<Long> roomIds) {
        this.roomIds = roomIds;
    }
}
