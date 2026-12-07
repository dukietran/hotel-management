package com.hotel.model;

/**
 * Lỗi vi phạm quy tắc nghiệp vụ (ví dụ: hủy đơn đã nhận phòng, đặt trùng phòng).
 * Thông báo được hiển thị trực tiếp cho người dùng.
 */
public class BusinessException extends RuntimeException {

    /** Mã phiên bản dùng khi tuần tự hóa (serialization) đối tượng. */
    private static final long serialVersionUID = 1L;

    /**
     * Tạo lỗi nghiệp vụ.
     *
     * @param message thông báo tiếng Việt hiển thị cho người dùng
     */
    public BusinessException(String message) {
        super(message);
    }
}
