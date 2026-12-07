package com.hotel.service;

import com.hotel.dto.BookingEstimate;
import com.hotel.dto.BookingForm;
import com.hotel.dto.WalkInBookingForm;
import com.hotel.model.Booking;
import com.hotel.model.BookingStatus;
import com.hotel.model.BusinessException;
import com.hotel.model.Customer;
import com.hotel.model.DiscountPolicy;
import com.hotel.model.Employee;
import com.hotel.model.MoneyText;
import com.hotel.model.NoDiscount;
import com.hotel.model.Promotion;
import com.hotel.model.Review;
import com.hotel.model.Room;
import com.hotel.model.RoomStatus;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.CustomerRepository;
import com.hotel.repository.EmployeeRepository;
import com.hotel.repository.PromotionRepository;
import com.hotel.repository.ReviewRepository;
import com.hotel.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Cài đặt nghiệp vụ đặt phòng: tìm phòng trống, tạm tính, tạo đơn (trực tuyến, tại quầy), xác nhận, hủy, đánh giá.
 * Mỗi hàm chạy trong một giao dịch CSDL (@Transactional): lỗi giữa chừng thì hủy mọi thay đổi.
 */
@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    /** Số đêm tối đa của một đơn. */
    private static final int MAX_NIGHTS = 30;

    /** Truy cập bảng bookings (đơn đặt phòng). */
    private final BookingRepository bookingRepository;
    /** Truy cập bảng rooms (phòng). */
    private final RoomRepository roomRepository;
    /** Truy cập bảng promotions (khuyến mãi). */
    private final PromotionRepository promotionRepository;
    /** Truy cập khách hàng trong bảng users. */
    private final CustomerRepository customerRepository;
    /** Truy cập nhân viên trong bảng users. */
    private final EmployeeRepository employeeRepository;
    /** Truy cập bảng reviews (đánh giá). */
    private final ReviewRepository reviewRepository;
    /** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản. */
    private final AccountService accountService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param bookingRepository truy cập bảng bookings (đơn đặt phòng)
     * @param roomRepository truy cập bảng rooms (phòng)
     * @param promotionRepository truy cập bảng promotions (khuyến mãi)
     * @param customerRepository truy cập khách hàng trong bảng users
     * @param employeeRepository truy cập nhân viên trong bảng users
     * @param reviewRepository truy cập bảng reviews (đánh giá)
     * @param accountService nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản
     */
    public BookingServiceImpl(BookingRepository bookingRepository, RoomRepository roomRepository,
                              PromotionRepository promotionRepository, CustomerRepository customerRepository,
                              EmployeeRepository employeeRepository, ReviewRepository reviewRepository,
                              AccountService accountService) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.promotionRepository = promotionRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.reviewRepository = reviewRepository;
        this.accountService = accountService;
    }

    // ------------------------------------------------------------------ tìm phòng, tạm tính

    /** Kiểm tra ngày và số khách rồi gọi truy vấn findAvailable của RoomRepository. */
    @Override
    @Transactional(readOnly = true)
    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, int guests,
                                         Long roomTypeId, BigDecimal minPrice, BigDecimal maxPrice) {
        validateDates(checkIn, checkOut);
        if (guests <= 0) {
            throw new BusinessException("Số khách phải lớn hơn 0.");
        }
        return roomRepository.findAvailable(checkIn, checkOut, guests, roomTypeId, minPrice, maxPrice);
    }

    /**
     * Tính tiền từng phòng theo giá hiện hành × số đêm; áp mã khuyến mãi nếu hợp lệ (mẫu Strategy), mã sai chỉ báo
     * thông báo chứ không báo lỗi.
     */
    @Override
    @Transactional(readOnly = true)
    public BookingEstimate estimateTotal(BookingForm form) {
        validateDates(form.getCheckInDate(), form.getCheckOutDate());
        List<Room> rooms = loadRooms(form, false);
        BookingEstimate estimate = new BookingEstimate();
        long nights = ChronoUnit.DAYS.between(form.getCheckInDate(), form.getCheckOutDate());
        estimate.setNights(nights);
        BigDecimal roomTotal = BigDecimal.ZERO;
        int capacity = 0;
        for (Room room : rooms) {
            BigDecimal price = room.getRoomType().getBasePrice();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(nights));
            estimate.getLines().add(new BookingEstimate.Line(room, price, subtotal));
            roomTotal = roomTotal.add(subtotal);
            capacity += room.getRoomType().getCapacity();
        }
        estimate.setRoomTotal(roomTotal);
        estimate.setTotalCapacity(capacity);

        DiscountPolicy policy = new NoDiscount();
        String code = normalizeCode(form.getPromotionCode());
        if (code != null) {
            Promotion promotion = findValidPromotion(code);
            if (promotion == null) {
                estimate.setPromotionMessage("Mã \"" + code + "\" không hợp lệ hoặc đã hết hạn.");
            } else {
                policy = promotion.toPolicy();
                estimate.setPromotion(promotion);
                estimate.setPromotionValid(true);
            }
        }
        BigDecimal discount = policy.calculateDiscount(roomTotal);
        estimate.setDiscount(discount);
        estimate.setTotal(roomTotal.subtract(discount));
        if (estimate.isPromotionValid()) {
            estimate.setPromotionMessage("Đã áp dụng mã " + code + ": giảm " + MoneyText.format(discount) + ".");
        }
        return estimate;
    }

    // ------------------------------------------------------------------ tạo đơn

    /**
     * Đơn khách tự đặt ở trạng thái Chờ xác nhận; việc kiểm tra và khóa phòng nằm trong buildBooking(). Giao dịch chạy
     * ở mức cô lập READ COMMITTED để câu đếm đơn trùng (chạy sau khi khóa phòng) thấy cả đơn mà giao dịch khác vừa lưu;
     * mức mặc định REPEATABLE READ của MySQL sẽ đọc lại ảnh chụp dữ liệu cũ và bỏ sót đơn đó.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Booking createBooking(Long customerId, BookingForm form) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy khách hàng."));
        Booking booking = buildBooking(customer, form);
        return bookingRepository.save(booking);
    }

    /**
     * Đơn tại quầy: dùng khách có sẵn hoặc tạo khách mới (chưa có tài khoản), ghi nhân viên tạo đơn và xác nhận ngay.
     * Chạy ở mức cô lập READ COMMITTED vì cùng lý do với createBooking().
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Booking createWalkInBooking(WalkInBookingForm form, Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy nhân viên."));
        Customer customer;
        if (form.getCustomerId() != null) {
            customer = customerRepository.findById(form.getCustomerId())
                    .orElseThrow(() -> new BusinessException("Không tìm thấy khách hàng."));
        } else {
            if (form.getNewCustomerName() == null || form.getNewCustomerName().isBlank()
                    || form.getNewCustomerPhone() == null || form.getNewCustomerPhone().isBlank()) {
                throw new BusinessException("Hãy chọn khách hàng có sẵn hoặc nhập họ tên và số điện thoại khách mới.");
            }
            customer = accountService.createWalkInCustomer(form.getNewCustomerName(), form.getNewCustomerPhone(),
                    form.getNewCustomerIdCard(), form.getNewCustomerEmail());
        }
        Booking booking = buildBooking(customer, form);
        booking.setCreatedBy(employee);
        booking.confirm();
        return bookingRepository.save(booking);
    }

    /**
     * Kiểm tra và dựng đơn: khóa từng phòng (SELECT ... FOR UPDATE) rồi đếm đơn trùng ngày,
     * để hai người đặt cùng lúc không thể giữ cùng một phòng.
     */
    private Booking buildBooking(Customer customer, BookingForm form) {
        validateDates(form.getCheckInDate(), form.getCheckOutDate());
        List<Room> rooms = loadRooms(form, true);
        int capacity = rooms.stream().mapToInt(r -> r.getRoomType().getCapacity()).sum();
        if (capacity < form.getNumGuests()) {
            throw new BusinessException("Các phòng đã chọn chỉ chứa tối đa " + capacity + " khách, ít hơn "
                    + form.getNumGuests() + " khách. Hãy chọn thêm phòng.");
        }
        Booking booking = new Booking(customer, form.getCheckInDate(), form.getCheckOutDate(), form.getNumGuests());
        String code = normalizeCode(form.getPromotionCode());
        if (code != null) {
            Promotion promotion = findValidPromotion(code);
            if (promotion == null) {
                throw new BusinessException("Mã khuyến mãi \"" + code + "\" không hợp lệ hoặc đã hết hạn.");
            }
            booking.setPromotion(promotion);
        }
        rooms.forEach(room -> booking.addRoom(room, room.getRoomType().getBasePrice()));
        return booking;
    }

    /**
     * Nạp các phòng đã chọn, mỗi phòng phải không bảo trì và không có đơn trùng ngày. Khi lock = true, khóa dòng
     * phòng theo thứ tự id tăng dần để tránh khóa chéo (deadlock).
     *
     * @param form thông tin đặt phòng có danh sách mã phòng
     * @param lock true để khóa dòng phòng (SELECT ... FOR UPDATE) khi tạo đơn
     * @return danh sách phòng hợp lệ
     * @throws BusinessException nếu chưa chọn phòng, phòng bảo trì hoặc đã có người đặt
     */
    private List<Room> loadRooms(BookingForm form, boolean lock) {
        if (form.getRoomIds() == null || form.getRoomIds().stream().noneMatch(Objects::nonNull)) {
            throw new BusinessException("Hãy chọn ít nhất một phòng.");
        }
        List<Long> ids = form.getRoomIds().stream().filter(Objects::nonNull).distinct().sorted().toList();
        List<Room> rooms = new ArrayList<>();
        for (Long id : ids) {
            Room room = (lock ? roomRepository.lockById(id) : roomRepository.findById(id))
                    .orElseThrow(() -> new BusinessException("Không tìm thấy phòng đã chọn."));
            if (room.getStatus() == RoomStatus.MAINTENANCE) {
                throw new BusinessException("Phòng " + room.getRoomNumber() + " đang bảo trì, hãy chọn phòng khác.");
            }
            if (bookingRepository.countOverlapping(room.getId(), form.getCheckInDate(), form.getCheckOutDate()) > 0) {
                throw new BusinessException("Phòng " + room.getRoomNumber()
                        + " đã có người đặt trong khoảng ngày này, hãy chọn phòng khác.");
            }
            rooms.add(room);
        }
        return rooms;
    }

    // ------------------------------------------------------------------ xử lý đơn

    /** Kiểm tra quyền sở hữu đơn và điều kiện tự hủy rồi chuyển đơn sang Đã hủy. */
    @Override
    public void cancelBooking(Long bookingId, Long customerId) {
        Booking booking = getBookingOfCustomer(bookingId, customerId);
        if (!booking.isCancellableByCustomer(LocalDate.now())) {
            throw new BusinessException("Chỉ hủy được đơn chưa nhận phòng và trước ngày nhận phòng.");
        }
        booking.cancel();
    }

    /** Chuyển đơn sang Đã hủy; quy tắc trạng thái nằm trong Booking.cancel(). */
    @Override
    public void cancelByStaff(Long bookingId) {
        getBooking(bookingId).cancel();
    }

    /** Chuyển đơn sang Đã xác nhận; quy tắc trạng thái nằm trong Booking.confirm(). */
    @Override
    public void confirmBooking(Long bookingId) {
        getBooking(bookingId).confirm();
    }

    /** Tìm đơn theo mã, không thấy thì báo lỗi nghiệp vụ. */
    @Override
    @Transactional(readOnly = true)
    public Booking getBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn đặt phòng #" + bookingId + "."));
    }

    /** Báo "không tìm thấy" cả khi đơn thuộc khách khác, để không lộ đơn của người khác. */
    @Override
    @Transactional(readOnly = true)
    public Booking getBookingOfCustomer(Long bookingId, Long customerId) {
        Booking booking = getBooking(bookingId);
        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Không tìm thấy đơn đặt phòng #" + bookingId + ".");
        }
        return booking;
    }

    /** Lấy đơn của khách qua BookingRepository. */
    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsOfCustomer(Long customerId) {
        return bookingRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    /**
     * Lọc trên danh sách đơn theo trạng thái và từ khóa không phân biệt hoa thường; nhập "#12" hoặc "12" đều tìm được
     * đơn số 12.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Booking> searchBookings(BookingStatus status, String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return bookingRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> q.isEmpty()
                        || ("#" + b.getId()).equals(q) || String.valueOf(b.getId()).equals(q)
                        || b.getCustomer().getFullName().toLowerCase(Locale.ROOT).contains(q)
                        || b.getCustomer().getPhone().contains(q)
                        || b.getRoomNumbers().contains(q))
                .toList();
    }

    /** Tạo đối tượng Review (tự kiểm tra điều kiện đánh giá) rồi lưu. */
    @Override
    public Review addReview(Long bookingId, Long customerId, int rating, String comment) {
        Booking booking = getBookingOfCustomer(bookingId, customerId);
        return reviewRepository.save(new Review(booking, rating, comment));
    }

    // ------------------------------------------------------------------ tiện ích

    /**
     * Kiểm tra ngày đặt: có đủ hai ngày, ngày nhận không ở quá khứ, ngày trả sau ngày nhận, không quá MAX_NIGHTS đêm.
     *
     * @param checkIn ngày nhận phòng
     * @param checkOut ngày trả phòng
     * @throws BusinessException nếu không hợp lệ
     */
    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new BusinessException("Hãy chọn ngày nhận phòng và ngày trả phòng.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BusinessException("Ngày nhận phòng không được ở trong quá khứ.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException("Ngày trả phòng phải sau ngày nhận phòng.");
        }
        if (ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_NIGHTS) {
            throw new BusinessException("Mỗi đơn đặt tối đa " + MAX_NIGHTS + " đêm.");
        }
    }

    /**
     * Chuẩn hóa mã khuyến mãi: bỏ khoảng trắng, đổi sang chữ hoa; chuỗi rỗng thành NULL.
     *
     * @param code mã khách nhập
     * @return mã đã chuẩn hóa hoặc NULL
     */
    private String normalizeCode(String code) {
        return (code == null || code.isBlank()) ? null : code.trim().toUpperCase(Locale.ROOT);
    }

    /** Trả về khuyến mãi nếu mã tồn tại và còn hiệu lực hôm nay, ngược lại null. */
    private Promotion findValidPromotion(String code) {
        return promotionRepository.findByCodeIgnoreCase(code)
                .filter(p -> p.isValidOn(LocalDate.now()))
                .orElse(null);
    }
}
