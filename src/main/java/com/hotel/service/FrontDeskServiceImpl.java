package com.hotel.service;

import com.hotel.dto.CheckInForm;
import com.hotel.dto.PaymentForm;
import com.hotel.model.Booking;
import com.hotel.model.BookingRoom;
import com.hotel.model.BusinessException;
import com.hotel.model.Customer;
import com.hotel.model.Employee;
import com.hotel.model.ExtraService;
import com.hotel.model.Invoice;
import com.hotel.model.Payment;
import com.hotel.model.PaymentFactory;
import com.hotel.model.Room;
import com.hotel.model.ServiceUsage;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.CustomerRepository;
import com.hotel.repository.EmployeeRepository;
import com.hotel.repository.ExtraServiceRepository;
import com.hotel.repository.InvoiceRepository;
import com.hotel.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cài đặt nghiệp vụ quầy lễ tân: nhận phòng (đối chiếu CCCD, đổi phòng), ghi dịch vụ, trả phòng và lập hóa đơn, thu
 * tiền, cập nhật tình trạng phòng. Mỗi hàm chạy trong một giao dịch CSDL (@Transactional).
 */
@Service
@Transactional
public class FrontDeskServiceImpl implements FrontDeskService {

    /** Truy cập bảng bookings (đơn đặt phòng). */
    private final BookingRepository bookingRepository;
    /** Truy cập bảng rooms (phòng). */
    private final RoomRepository roomRepository;
    /** Truy cập khách hàng trong bảng users. */
    private final CustomerRepository customerRepository;
    /** Truy cập nhân viên trong bảng users. */
    private final EmployeeRepository employeeRepository;
    /** Truy cập bảng services (dịch vụ). */
    private final ExtraServiceRepository extraServiceRepository;
    /** Truy cập bảng invoices (hóa đơn). */
    private final InvoiceRepository invoiceRepository;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param bookingRepository truy cập bảng bookings (đơn đặt phòng)
     * @param roomRepository truy cập bảng rooms (phòng)
     * @param customerRepository truy cập khách hàng trong bảng users
     * @param employeeRepository truy cập nhân viên trong bảng users
     * @param extraServiceRepository truy cập bảng services (dịch vụ)
     * @param invoiceRepository truy cập bảng invoices (hóa đơn)
     */
    public FrontDeskServiceImpl(BookingRepository bookingRepository, RoomRepository roomRepository,
                                CustomerRepository customerRepository, EmployeeRepository employeeRepository,
                                ExtraServiceRepository extraServiceRepository, InvoiceRepository invoiceRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.extraServiceRepository = extraServiceRepository;
        this.invoiceRepository = invoiceRepository;
    }

    // ------------------------------------------------------------------ nhận phòng

    /**
     * Duyệt từng dòng phòng của đơn: nếu lễ tân chọn phòng khác thì đổi phòng; sau đó kiểm tra tổng sức chứa và gọi
     * Booking.checkIn(). Chạy ở mức cô lập READ COMMITTED để khi đổi phòng, câu đếm đơn trùng (sau khi khóa phòng mới)
     * thấy cả đơn mà giao dịch khác vừa lưu.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void checkIn(Long bookingId, CheckInForm form) {
        Booking booking = findBooking(bookingId);
        verifyIdCard(booking.getCustomer(), form.getIdCardNo());

        List<Long> bookingRoomIds = form.getBookingRoomIds() == null ? List.of() : form.getBookingRoomIds();
        List<Long> roomIds = form.getRoomIds() == null ? List.of() : form.getRoomIds();
        for (int i = 0; i < bookingRoomIds.size(); i++) {
            Long bookingRoomId = bookingRoomIds.get(i);
            Long newRoomId = i < roomIds.size() ? roomIds.get(i) : null;
            BookingRoom line = booking.getBookingRooms().stream()
                    .filter(br -> br.getId().equals(bookingRoomId))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("Dòng phòng không thuộc đơn này."));
            if (newRoomId != null && !newRoomId.equals(line.getRoom().getId())) {
                changeRoom(booking, line, newRoomId);
            }
        }
        if (booking.getTotalCapacity() < booking.getNumGuests()) {
            throw new BusinessException("Các phòng sau khi đổi chỉ chứa tối đa " + booking.getTotalCapacity()
                    + " khách, ít hơn " + booking.getNumGuests() + " khách của đơn.");
        }
        booking.checkIn(LocalDate.now());
    }

    /**
     * Đối chiếu số CCCD/hộ chiếu: bắt buộc nhập; nếu số mới thuộc khách khác thì báo lỗi, ngược lại lưu vào hồ sơ
     * khách.
     *
     * @param customer khách của đơn
     * @param idCardNo số CCCD lễ tân nhập
     * @throws BusinessException nếu để trống hoặc trùng với khách khác
     */
    private void verifyIdCard(Customer customer, String idCardNo) {
        if (idCardNo == null || idCardNo.isBlank()) {
            throw new BusinessException("Hãy nhập số CCCD/hộ chiếu của khách để nhận phòng.");
        }
        String value = idCardNo.trim();
        if (value.equals(customer.getIdCardNo())) {
            return;
        }
        customerRepository.findByIdCardNo(value)
                .filter(other -> !other.getId().equals(customer.getId()))
                .ifPresent(other -> {
                    throw new BusinessException("Số CCCD/hộ chiếu " + value + " đã thuộc về khách hàng khác.");
                });
        customer.setIdCardNo(value);
    }

    /**
     * Đổi một dòng phòng của đơn sang phòng khác: khóa phòng mới, kiểm tra không trùng phòng trong đơn và không có
     * đơn khác trùng ngày.
     *
     * @param booking đơn đang nhận phòng
     * @param line dòng phòng cần đổi
     * @param newRoomId mã phòng mới
     * @throws BusinessException nếu phòng mới không dùng được
     */
    private void changeRoom(Booking booking, BookingRoom line, Long newRoomId) {
        Room newRoom = roomRepository.lockById(newRoomId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy phòng cần đổi."));
        boolean alreadyInBooking = booking.getBookingRooms().stream()
                .anyMatch(br -> br != line && br.getRoom().getId().equals(newRoomId));
        if (alreadyInBooking) {
            throw new BusinessException("Phòng " + newRoom.getRoomNumber() + " đã có trong đơn.");
        }
        long conflicts = bookingRepository.countOverlappingExcept(newRoomId, booking.getCheckInDate(),
                booking.getCheckOutDate(), booking.getId());
        if (conflicts > 0) {
            throw new BusinessException("Phòng " + newRoom.getRoomNumber() + " đã có đơn khác trong khoảng ngày này.");
        }
        line.changeRoom(newRoom);
    }

    /** Gộp phòng đang có trong đơn với các phòng Sẵn sàng còn trống trong khoảng ngày của đơn. */
    @Override
    @Transactional(readOnly = true)
    public List<Room> findRoomsForCheckIn(Booking booking) {
        Map<Long, Room> options = new LinkedHashMap<>();
        booking.getBookingRooms().forEach(br -> options.put(br.getRoom().getId(), br.getRoom()));
        roomRepository.findAvailable(booking.getCheckInDate(), booking.getCheckOutDate(), 1, null, null, null)
                .stream()
                .filter(Room::isReadyForCheckIn)
                .forEach(room -> options.putIfAbsent(room.getId(), room));
        List<Room> result = new ArrayList<>(options.values());
        result.sort(Comparator.comparing(Room::getRoomNumber));
        return result;
    }

    // ------------------------------------------------------------------ dịch vụ

    /** Tìm dịch vụ rồi gọi Booking.addService() (đơn tự kiểm tra trạng thái và số lượng). */
    @Override
    public ServiceUsage addService(Long bookingId, Long serviceId, int quantity) {
        Booking booking = findBooking(bookingId);
        if (serviceId == null) {
            throw new BusinessException("Hãy chọn dịch vụ.");
        }
        ExtraService service = extraServiceRepository.findById(serviceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy dịch vụ."));
        return booking.addService(service, quantity);
    }

    /** Gọi Booking.removeService() trên đơn tìm được. */
    @Override
    public void removeService(Long bookingId, Long usageId) {
        findBooking(bookingId).removeService(usageId);
    }

    // ------------------------------------------------------------------ trả phòng, hóa đơn, thanh toán

    /**
     * Trả phòng, tạo Invoice và tính tiền với chính sách giảm giá của đơn (đa hình qua DiscountPolicy), rồi lưu hóa
     * đơn.
     */
    @Override
    public Invoice checkOut(Long bookingId, Long employeeId) {
        Booking booking = findBooking(bookingId);
        Employee employee = findEmployee(employeeId);
        booking.checkOut();
        Invoice invoice = new Invoice(booking, employee);
        invoice.calculate(booking.getDiscountPolicy());
        return invoiceRepository.save(invoice);
    }

    /** Tìm hóa đơn theo mã, không thấy thì báo lỗi nghiệp vụ. */
    @Override
    @Transactional(readOnly = true)
    public Invoice getInvoice(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hóa đơn #" + invoiceId + "."));
    }

    /** Lấy hóa đơn qua InvoiceRepository. */
    @Override
    @Transactional(readOnly = true)
    public List<Invoice> listInvoices() {
        return invoiceRepository.findAllByOrderByIssuedAtDesc();
    }

    /**
     * Dùng PaymentFactory tạo đúng loại thanh toán, ghi nhân viên thu rồi thêm vào hóa đơn (Invoice tự kiểm tra số
     * tiền và cập nhật trạng thái).
     */
    @Override
    public Payment addPayment(Long invoiceId, PaymentForm form, Long employeeId) {
        Invoice invoice = getInvoice(invoiceId);
        Payment payment = PaymentFactory.create(form.getMethod(), form.getAmount(), form.getCashReceived(),
                form.getCardLast4(), form.getApprovalCode(), form.getTransactionRef());
        payment.setReceivedBy(findEmployee(employeeId));
        invoice.addPayment(payment);
        invoiceRepository.flush();
        return payment;
    }

    // ------------------------------------------------------------------ tình trạng phòng

    /** Gọi Room.markReady() trên phòng tìm được. */
    @Override
    public void markRoomReady(Long roomId) {
        findRoom(roomId).markReady();
    }

    /** Gọi Room.markMaintenance() trên phòng tìm được. */
    @Override
    public void markRoomMaintenance(Long roomId) {
        findRoom(roomId).markMaintenance();
    }

    // ------------------------------------------------------------------ tiện ích

    /**
     * Tìm đơn theo mã.
     *
     * @param bookingId mã đơn
     * @return đơn đặt phòng
     * @throws BusinessException nếu không tìm thấy
     */
    private Booking findBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn đặt phòng #" + bookingId + "."));
    }

    /**
     * Tìm nhân viên theo mã.
     *
     * @param employeeId mã nhân viên
     * @return nhân viên
     * @throws BusinessException nếu không tìm thấy
     */
    private Employee findEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy nhân viên."));
    }

    /**
     * Tìm phòng theo mã.
     *
     * @param roomId mã phòng
     * @return phòng
     * @throws BusinessException nếu không tìm thấy
     */
    private Room findRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy phòng."));
    }
}
