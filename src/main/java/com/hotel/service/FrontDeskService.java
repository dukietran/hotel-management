package com.hotel.service;

import com.hotel.dto.CheckInForm;
import com.hotel.dto.PaymentForm;
import com.hotel.model.Booking;
import com.hotel.model.Invoice;
import com.hotel.model.Payment;
import com.hotel.model.Room;
import com.hotel.model.ServiceUsage;

import java.util.List;

/** Nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, hóa đơn, thanh toán, tình trạng phòng. */
public interface FrontDeskService {

    /**
     * Nhận phòng: đối chiếu số CCCD/hộ chiếu của khách, đổi phòng nếu lễ tân chọn phòng khác, rồi chuyển đơn sang
     * Đang ở.
     *
     * @param bookingId mã đơn
     * @param form số CCCD và các phòng chọn lại (nếu đổi phòng)
     * @throws com.hotel.model.BusinessException nếu thiếu CCCD, CCCD thuộc khách khác, phòng đổi không trống hoặc
     *     không đủ chỗ
     */
    void checkIn(Long bookingId, CheckInForm form);

    /**
     * Các phòng có thể chọn khi nhận phòng: phòng hiện tại và các phòng sẵn sàng còn trống trong khoảng ngày.
     *
     * @param booking đơn đang nhận phòng
     * @return danh sách phòng có thể chọn, sắp theo số phòng
     */
    List<Room> findRoomsForCheckIn(Booking booking);

    /**
     * Ghi nhận khách dùng dịch vụ trong thời gian ở; đơn giá được chốt lúc ghi.
     *
     * @param bookingId mã đơn
     * @param serviceId mã dịch vụ
     * @param quantity số lượng
     * @return dòng dịch vụ vừa ghi
     * @throws com.hotel.model.BusinessException nếu đơn không ở trạng thái Đang ở, dịch vụ không tồn tại hoặc số
     *     lượng không hợp lệ
     */
    ServiceUsage addService(Long bookingId, Long serviceId, int quantity);

    /**
     * Xóa một dòng dịch vụ ghi nhầm.
     *
     * @param bookingId mã đơn
     * @param usageId mã dòng dịch vụ
     * @throws com.hotel.model.BusinessException nếu đơn không ở trạng thái Đang ở
     */
    void removeService(Long bookingId, Long usageId);

    /**
     * Trả phòng và lập hóa đơn tự động (tiền phòng + dịch vụ − khuyến mãi); các phòng chuyển sang Đang dọn.
     *
     * @param bookingId mã đơn
     * @param employeeId mã nhân viên lập hóa đơn
     * @return hóa đơn vừa lập
     * @throws com.hotel.model.BusinessException nếu đơn không ở trạng thái Đang ở
     */
    Invoice checkOut(Long bookingId, Long employeeId);

    /**
     * Lấy hóa đơn theo mã.
     *
     * @param invoiceId mã hóa đơn
     * @return hóa đơn
     * @throws com.hotel.model.BusinessException nếu không tìm thấy
     */
    Invoice getInvoice(Long invoiceId);

    /**
     * Lấy mọi hóa đơn, mới nhất trước.
     *
     * @return danh sách hóa đơn
     */
    List<Invoice> listInvoices();

    /**
     * Thu tiền cho hóa đơn (được thu nhiều lần, bằng tiền mặt, thẻ hoặc chuyển khoản).
     *
     * @param invoiceId mã hóa đơn
     * @param form phương thức, số tiền và thông tin riêng của phương thức
     * @param employeeId mã nhân viên thu tiền
     * @return lần thanh toán vừa ghi
     * @throws com.hotel.model.BusinessException nếu số tiền vượt số còn lại, hóa đơn đã thu đủ hoặc thiếu thông tin
     */
    Payment addPayment(Long invoiceId, PaymentForm form, Long employeeId);

    /**
     * Chuyển phòng sang Sẵn sàng (sau khi dọn xong).
     *
     * @param roomId mã phòng
     * @throws com.hotel.model.BusinessException nếu phòng đang có khách
     */
    void markRoomReady(Long roomId);

    /**
     * Chuyển phòng sang Bảo trì.
     *
     * @param roomId mã phòng
     * @throws com.hotel.model.BusinessException nếu phòng đang có khách
     */
    void markRoomMaintenance(Long roomId);
}
