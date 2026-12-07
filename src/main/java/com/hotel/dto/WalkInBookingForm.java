package com.hotel.dto;

/** Form lễ tân tạo đơn cho khách đến quầy / gọi điện: chọn khách cũ hoặc nhập khách mới. */
public class WalkInBookingForm extends BookingForm {

    /** Mã khách hàng có sẵn; để trống nếu nhập khách mới. */
    private Long customerId;

    /** Họ tên khách mới. */
    private String newCustomerName;

    /** Số điện thoại khách mới. */
    private String newCustomerPhone;

    /** Số CCCD/hộ chiếu khách mới. */
    private String newCustomerIdCard;

    /** Email khách mới. */
    private String newCustomerEmail;

    /** Trả về mã khách hàng có sẵn; để trống nếu nhập khách mới. */
    public Long getCustomerId() {
        return customerId;
    }

    /** Gán mã khách hàng có sẵn; để trống nếu nhập khách mới. */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /** Trả về họ tên khách mới. */
    public String getNewCustomerName() {
        return newCustomerName;
    }

    /** Gán họ tên khách mới. */
    public void setNewCustomerName(String newCustomerName) {
        this.newCustomerName = newCustomerName;
    }

    /** Trả về số điện thoại khách mới. */
    public String getNewCustomerPhone() {
        return newCustomerPhone;
    }

    /** Gán số điện thoại khách mới. */
    public void setNewCustomerPhone(String newCustomerPhone) {
        this.newCustomerPhone = newCustomerPhone;
    }

    /** Trả về số CCCD/hộ chiếu khách mới. */
    public String getNewCustomerIdCard() {
        return newCustomerIdCard;
    }

    /** Gán số CCCD/hộ chiếu khách mới. */
    public void setNewCustomerIdCard(String newCustomerIdCard) {
        this.newCustomerIdCard = newCustomerIdCard;
    }

    /** Trả về email khách mới. */
    public String getNewCustomerEmail() {
        return newCustomerEmail;
    }

    /** Gán email khách mới. */
    public void setNewCustomerEmail(String newCustomerEmail) {
        this.newCustomerEmail = newCustomerEmail;
    }
}
