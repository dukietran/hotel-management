package com.hotel.dto;

/** Form thêm / sửa phòng. */
public class RoomForm {

    /** Mã phòng trong CSDL; rỗng khi thêm mới. */
    private Long id;

    /** Số phòng. */
    private String roomNumber;

    /** Tầng. */
    private int floor = 1;

    /** Mã loại phòng được chọn. */
    private Long roomTypeId;

    /** Trả về mã phòng trong CSDL; rỗng khi thêm mới. */
    public Long getId() {
        return id;
    }

    /** Gán mã phòng trong CSDL; rỗng khi thêm mới. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Trả về số phòng. */
    public String getRoomNumber() {
        return roomNumber;
    }

    /** Gán số phòng. */
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    /** Trả về tầng. */
    public int getFloor() {
        return floor;
    }

    /** Gán tầng. */
    public void setFloor(int floor) {
        this.floor = floor;
    }

    /** Trả về mã loại phòng được chọn. */
    public Long getRoomTypeId() {
        return roomTypeId;
    }

    /** Gán mã loại phòng được chọn. */
    public void setRoomTypeId(Long roomTypeId) {
        this.roomTypeId = roomTypeId;
    }
}
