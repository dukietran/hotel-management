package com.hotel.service;

import com.hotel.dto.BookingEstimate;
import com.hotel.dto.BookingForm;
import com.hotel.dto.WalkInBookingForm;
import com.hotel.model.Booking;
import com.hotel.model.BookingStatus;
import com.hotel.model.Review;
import com.hotel.model.Room;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Nghiệp vụ đặt phòng. Tầng Controller chỉ phụ thuộc vào interface này
 * (lớp cài đặt: BookingServiceImpl, được Spring tiêm qua constructor).
 */
public interface BookingService {

    /**
     * Tìm các phòng còn trống cho khoảng ngày và bộ lọc: không bảo trì, đủ sức chứa và không có đơn còn hiệu lực
     * trùng ngày.
     *
     * @param checkIn ngày nhận phòng
     * @param checkOut ngày trả phòng
     * @param guests số khách
     * @param roomTypeId lọc theo loại phòng, NULL là mọi loại
     * @param minPrice giá thấp nhất, NULL là không lọc
     * @param maxPrice giá cao nhất, NULL là không lọc
     * @return danh sách phòng trống, giá thấp trước
     * @throws com.hotel.model.BusinessException nếu ngày hoặc số khách không hợp lệ
     */
    List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, int guests,
                                  Long roomTypeId, BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Tạm tính trước khi khách xác nhận đặt phòng: tiền từng phòng, tổng sức chứa, giảm giá theo mã khuyến mãi.
     *
     * @param form các phòng đã chọn, ngày ở, số khách, mã khuyến mãi
     * @return kết quả tạm tính để hiển thị
     * @throws com.hotel.model.BusinessException nếu ngày không hợp lệ hoặc phòng không đặt được
     */
    BookingEstimate estimateTotal(BookingForm form);

    /**
     * Khách tự đặt trực tuyến: đơn ở trạng thái PENDING chờ lễ tân xác nhận.
     *
     * @param customerId mã khách hàng đang đăng nhập
     * @param form thông tin đặt phòng
     * @return đơn vừa tạo
     * @throws com.hotel.model.BusinessException nếu phòng đã có người đặt, không đủ chỗ hoặc mã khuyến mãi không hợp lệ
     */
    Booking createBooking(Long customerId, BookingForm form);

    /**
     * Lễ tân tạo đơn cho khách đến quầy / gọi điện: đơn được xác nhận ngay.
     *
     * @param form thông tin đặt phòng, kèm khách có sẵn hoặc thông tin khách mới
     * @param employeeId mã lễ tân tạo đơn
     * @return đơn vừa tạo
     * @throws com.hotel.model.BusinessException nếu dữ liệu không hợp lệ
     */
    Booking createWalkInBooking(WalkInBookingForm form, Long employeeId);

    /**
     * Khách tự hủy đơn của mình; chỉ được hủy đơn chưa nhận phòng và trước ngày nhận phòng.
     *
     * @param bookingId mã đơn
     * @param customerId mã khách hàng đang đăng nhập
     * @throws com.hotel.model.BusinessException nếu không được hủy
     */
    void cancelBooking(Long bookingId, Long customerId);

    /**
     * Lễ tân hủy đơn (ví dụ khách không đến); đơn phải đang chờ xác nhận hoặc đã xác nhận.
     *
     * @param bookingId mã đơn
     * @throws com.hotel.model.BusinessException nếu đơn không hủy được
     */
    void cancelByStaff(Long bookingId);

    /**
     * Lễ tân xác nhận đơn khách đặt trực tuyến.
     *
     * @param bookingId mã đơn
     * @throws com.hotel.model.BusinessException nếu đơn không ở trạng thái Chờ xác nhận
     */
    void confirmBooking(Long bookingId);

    /**
     * Lấy một đơn theo mã.
     *
     * @param bookingId mã đơn
     * @return đơn đặt phòng
     * @throws com.hotel.model.BusinessException nếu không tìm thấy
     */
    Booking getBooking(Long bookingId);

    /**
     * Lấy một đơn và kiểm tra đơn thuộc về khách đang đăng nhập (khách không xem được đơn của người khác).
     *
     * @param bookingId mã đơn
     * @param customerId mã khách hàng
     * @return đơn đặt phòng
     * @throws com.hotel.model.BusinessException nếu không tìm thấy hoặc đơn của người khác
     */
    Booking getBookingOfCustomer(Long bookingId, Long customerId);

    /**
     * Lấy các đơn của một khách hàng, mới nhất trước.
     *
     * @param customerId mã khách hàng
     * @return danh sách đơn
     */
    List<Booking> getBookingsOfCustomer(Long customerId);

    /**
     * Tìm đơn cho lễ tân: lọc theo trạng thái và từ khóa (mã đơn, tên khách, số điện thoại, số phòng).
     *
     * @param status trạng thái cần lọc, NULL là mọi trạng thái
     * @param keyword từ khóa, để trống là không lọc
     * @return danh sách đơn phù hợp, mới nhất trước
     */
    List<Booking> searchBookings(BookingStatus status, String keyword);

    /**
     * Khách gửi đánh giá cho đơn đã trả phòng.
     *
     * @param bookingId mã đơn
     * @param customerId mã khách hàng
     * @param rating số sao từ 1 đến 5
     * @param comment nhận xét
     * @return đánh giá vừa lưu
     * @throws com.hotel.model.BusinessException nếu đơn chưa trả phòng, đã đánh giá hoặc số sao không hợp lệ
     */
    Review addReview(Long bookingId, Long customerId, int rating, String comment);
}
