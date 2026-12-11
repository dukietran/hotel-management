package com.hotel;

import com.hotel.model.Booking;
import com.hotel.model.BookingRoom;
import com.hotel.model.BookingStatus;
import com.hotel.model.Customer;
import com.hotel.model.ExtraService;
import com.hotel.model.Invoice;
import com.hotel.model.InvoiceStatus;
import com.hotel.model.Review;
import com.hotel.model.Room;
import com.hotel.model.RoomStatus;
import com.hotel.model.RoomType;
import com.hotel.model.UserStatus;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.CustomerRepository;
import com.hotel.repository.ExtraServiceRepository;
import com.hotel.repository.InvoiceRepository;
import com.hotel.repository.PromotionRepository;
import com.hotel.repository.ReviewRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.RoomTypeRepository;
import com.hotel.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử tích hợp toàn bộ ứng dụng (Spring Boot + H2 + dữ liệu mẫu): render mọi trang,
 * chạy các luồng nghiệp vụ chính của 4 tác nhân và kiểm tra phân quyền.
 * Mỗi test chạy trong một giao dịch và được rollback nên không ảnh hưởng lẫn nhau.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HotelFlowIntegrationTest {

    /** Gửi yêu cầu HTTP giả lập tới ứng dụng (kèm mã CSRF khi cần) mà không cần chạy máy chủ thật. */
    @Autowired private MockMvc mvc;
    /** Đọc đơn đặt phòng để lấy dữ liệu đầu vào và kiểm tra trạng thái đơn sau mỗi bước. */
    @Autowired private BookingRepository bookingRepository;
    /** Tìm phòng theo số phòng và kiểm tra phòng mới do quản lý thêm. */
    @Autowired private RoomRepository roomRepository;
    /** Lấy loại phòng (giá thấp trước) dùng trong các kịch bản đặt phòng và quản lý. */
    @Autowired private RoomTypeRepository roomTypeRepository;
    /** Tìm tài khoản theo tên đăng nhập để lấy mã người dùng, kiểm tra đăng ký và khóa tài khoản. */
    @Autowired private UserRepository userRepository;
    /** Lấy một khách hàng có sẵn để mở trang hồ sơ khách của lễ tân. */
    @Autowired private CustomerRepository customerRepository;
    /** Lấy dịch vụ để ghi nhận khi khách đang ở và để kiểm tra trang quản lý dịch vụ. */
    @Autowired private ExtraServiceRepository serviceRepository;
    /** Đọc hóa đơn sau khi trả phòng để kiểm tra số tiền và trạng thái thanh toán. */
    @Autowired private InvoiceRepository invoiceRepository;
    /** Lấy mã khuyến mãi để mở trang sửa và kiểm tra mã mới do quản lý tạo. */
    @Autowired private PromotionRepository promotionRepository;
    /** Lấy một đánh giá đang hiển thị và kiểm tra nó bị ẩn sau khi quản lý kiểm duyệt. */
    @Autowired private ReviewRepository reviewRepository;

    /** Ngày chạy kiểm thử; dữ liệu mẫu được nạp theo ngày này. */
    private final LocalDate today = LocalDate.now();

    /**
     * Tìm phòng mẫu theo số phòng.
     *
     * @param number số phòng
     * @return phòng
     */
    private Room room(String number) {
        return roomRepository.findAllByOrderByRoomNumberAsc().stream()
                .filter(r -> r.getRoomNumber().equals(number)).findFirst().orElseThrow();
    }

    /**
     * Tìm khách hàng mẫu theo tên đăng nhập.
     *
     * @param username tên đăng nhập
     * @return khách hàng
     */
    private Customer customer(String username) {
        return (Customer) userRepository.findByUsername(username).orElseThrow();
    }

    // ================================================================ khách vãng lai (chưa đăng nhập)

    /** Kiểm thử: Trang công khai hiển thị được. */
    @Test
    @DisplayName("Trang công khai hiển thị được")
    void publicPages() throws Exception {
        RoomType type = roomTypeRepository.findAllByOrderByBasePriceAsc().get(0);
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(containsString("Thanh Bình Hotel")));
        mvc.perform(get("/rooms/search")).andExpect(status().isOk());
        mvc.perform(get("/rooms/search").param("checkIn", today.plusDays(1).toString())
                        .param("checkOut", today.plusDays(3).toString()).param("guests", "3"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Tiếp tục đặt phòng")));
        mvc.perform(get("/rooms/search").param("checkIn", today.minusDays(1).toString()))
                .andExpect(status().isOk()).andExpect(content().string(containsString("quá khứ")));
        mvc.perform(get("/room-types/" + type.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString(type.getName())));
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("Tài khoản demo")));
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/css/app.css")).andExpect(status().isOk());
        mvc.perform(get("/webjars/bootstrap/5.3.3/css/bootstrap.min.css")).andExpect(status().isOk());
    }

    /** Kiểm thử: Chưa đăng nhập thì bị chuyển sang trang đăng nhập. */
    @Test
    @DisplayName("Chưa đăng nhập thì bị chuyển sang trang đăng nhập")
    void anonymousRedirectedToLogin() throws Exception {
        mvc.perform(get("/my/bookings")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/staff")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/admin/reports")).andExpect(status().is3xxRedirection());
    }

    /** Kiểm thử: Đăng ký tài khoản khách hàng. */
    @Test
    @DisplayName("Đăng ký tài khoản khách hàng")
    void register() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "sinhvien01").param("password", "123456").param("confirmPassword", "123456")
                        .param("fullName", "Sinh Viên Test").param("email", "sv01@example.com").param("phone", "0987654321"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?username=sinhvien01"));
        assertThat(userRepository.existsByUsername("sinhvien01")).isTrue();

        mvc.perform(post("/register").with(csrf())
                        .param("username", "khach01").param("password", "123456").param("confirmPassword", "123456")
                        .param("fullName", "Trùng tên").param("email", "khac@example.com").param("phone", "0987654322"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("đã được sử dụng")));
        mvc.perform(post("/register").with(csrf()).param("username", "ab").param("password", "1")
                        .param("confirmPassword", "2").param("fullName", "").param("email", "x").param("phone", "12"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("is-invalid")));
    }

    /** Kiểm thử: Đăng nhập: chuyển đến trang chính theo vai trò; tài khoản khóa bị từ chối. */
    @Test
    @DisplayName("Đăng nhập: chuyển đến trang chính theo vai trò; tài khoản khóa bị từ chối")
    void loginByRole() throws Exception {
        mvc.perform(formLogin("/login").user("khach01").password("123456"))
                .andExpect(authenticated().withUsername("khach01")).andExpect(redirectedUrl("/"));
        mvc.perform(formLogin("/login").user("letan").password("123456")).andExpect(redirectedUrl("/staff"));
        mvc.perform(formLogin("/login").user("quanly").password("123456")).andExpect(redirectedUrl("/admin/reports"));
        mvc.perform(formLogin("/login").user("quanly").password("sai-mat-khau"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    // ================================================================ khách hàng

    /** Kiểm thử: Khách hàng: đặt phòng có mã giảm giá, xem đơn, hủy đơn. */
    @Test
    @WithUserDetails("khach01")
    @DisplayName("Khách hàng: đặt phòng có mã giảm giá, xem đơn, hủy đơn")
    void customerBookingFlow() throws Exception {
        Room room = room("101");
        String in = today.plusDays(20).toString();
        String out = today.plusDays(22).toString();

        mvc.perform(get("/booking/new").param("roomIds", room.getId().toString()).param("checkInDate", in)
                        .param("checkOutDate", out).param("numGuests", "2").param("promotionCode", "giam10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đã áp dụng mã GIAM10")));

        MvcResult created = mvc.perform(post("/booking").with(csrf()).param("roomIds", room.getId().toString())
                        .param("checkInDate", in).param("checkOutDate", out).param("numGuests", "2").param("promotionCode", "GIAM10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/my/bookings/*"))
                .andReturn();
        String location = created.getResponse().getRedirectedUrl();
        Long bookingId = Long.valueOf(location.substring(location.lastIndexOf('/') + 1));
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.getPromotion().getCode()).isEqualTo("GIAM10");

        mvc.perform(get("/my/bookings")).andExpect(status().isOk()).andExpect(content().string(containsString("#" + bookingId)));
        mvc.perform(get("/my/bookings/" + bookingId)).andExpect(status().isOk()).andExpect(content().string(containsString("Hủy đơn")));
        mvc.perform(post("/my/bookings/" + bookingId + "/cancel").with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(bookingRepository.findById(bookingId).orElseThrow().getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    /** Kiểm thử: Không thể đặt trùng phòng trong cùng khoảng ngày. */
    @Test
    @WithUserDetails("khach02")
    @DisplayName("Không thể đặt trùng phòng trong cùng khoảng ngày")
    void noDoubleBooking() throws Exception {
        Room room = room("201");
        String in = today.plusDays(40).toString();
        String out = today.plusDays(41).toString();
        mvc.perform(post("/booking").with(csrf()).param("roomIds", room.getId().toString())
                        .param("checkInDate", in).param("checkOutDate", out).param("numGuests", "1"))
                .andExpect(flash().attributeExists("success"));
        mvc.perform(post("/booking").with(csrf()).param("roomIds", room.getId().toString())
                        .param("checkInDate", today.plusDays(39).toString()).param("checkOutDate", out).param("numGuests", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", containsString("đã có người đặt")));
    }

    /** Kiểm thử: Khách hàng: đánh giá kỳ lưu trú đã trả phòng; không xem được đơn của người khác. */
    @Test
    @WithUserDetails("khach01")
    @DisplayName("Khách hàng: đánh giá kỳ lưu trú đã trả phòng; không xem được đơn của người khác")
    void customerReviewAndOwnership() throws Exception {
        Customer me = customer("khach01");
        Booking stay = bookingRepository.findByCustomerIdOrderByCreatedAtDesc(me.getId()).stream()
                .filter(Booking::canBeReviewed).findFirst().orElseThrow();
        mvc.perform(get("/my/bookings/" + stay.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Gửi đánh giá")));
        mvc.perform(post("/my/bookings/" + stay.getId() + "/review").with(csrf()).param("rating", "5").param("comment", "Rất tuyệt"))
                .andExpect(status().is3xxRedirection());
        assertThat(bookingRepository.findById(stay.getId()).orElseThrow().getReview().getRating()).isEqualTo(5);

        Customer other = customer("khach02");
        Booking notMine = bookingRepository.findByCustomerIdOrderByCreatedAtDesc(other.getId()).get(0);
        mvc.perform(get("/my/bookings/" + notMine.getId())).andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }

    /** Kiểm thử: Khách hàng: cập nhật thông tin, đổi mật khẩu; không vào được khu vực nhân viên. */
    @Test
    @WithUserDetails("khach01")
    @DisplayName("Khách hàng: cập nhật thông tin, đổi mật khẩu; không vào được khu vực nhân viên")
    void customerAccountAndAccessControl() throws Exception {
        mvc.perform(get("/account/profile")).andExpect(status().isOk());
        mvc.perform(post("/account/profile").with(csrf()).param("fullName", "Nguyễn Văn An Mới")
                        .param("email", "an.moi@example.com").param("phone", "0912345678").param("idCardNo", "001099001234"))
                .andExpect(status().is3xxRedirection());
        assertThat(customer("khach01").getFullName()).isEqualTo("Nguyễn Văn An Mới");
        mvc.perform(get("/account/password")).andExpect(status().isOk());
        mvc.perform(post("/account/password").with(csrf()).param("currentPassword", "123456")
                        .param("newPassword", "654321").param("confirmPassword", "654321"))
                .andExpect(flash().attributeExists("success"));
        mvc.perform(post("/account/password").with(csrf()).param("currentPassword", "sai")
                        .param("newPassword", "111111").param("confirmPassword", "111111"))
                .andExpect(flash().attributeExists("error"));

        mvc.perform(get("/staff")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/reports")).andExpect(status().isForbidden());
    }

    // ================================================================ lễ tân

    /** Kiểm thử: Lễ tân: mọi trang của quầy lễ tân hiển thị được. */
    @Test
    @WithUserDetails("letan")
    @DisplayName("Lễ tân: mọi trang của quầy lễ tân hiển thị được")
    void receptionistPages() throws Exception {
        Customer walkIn = customerRepository.findAllByOrderByFullNameAsc().get(0);
        for (String url : new String[]{"/staff", "/staff/rooms", "/staff/rooms?date=" + today.plusDays(3),
                "/staff/bookings", "/staff/bookings?status=PENDING", "/staff/bookings?q=An", "/staff/bookings/new",
                "/staff/bookings/new?checkInDate=" + today.plusDays(5) + "&checkOutDate=" + today.plusDays(7),
                "/staff/invoices", "/staff/customers", "/staff/customers?q=0912", "/staff/customers/" + walkIn.getId(),
                "/account/profile", "/rooms/search"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        for (Booking b : bookingRepository.findAllByOrderByCreatedAtDesc().subList(0, 12)) {
            mvc.perform(get("/staff/bookings/" + b.getId())).andExpect(status().isOk());
        }
        Invoice invoice = invoiceRepository.findAllByOrderByIssuedAtDesc().get(0);
        mvc.perform(get("/staff/invoices/" + invoice.getId())).andExpect(status().isOk());
        mvc.perform(get("/staff/invoices/" + invoice.getId() + "/print")).andExpect(status().isOk())
                .andExpect(content().string(containsString("HÓA ĐƠN THANH TOÁN")));
        mvc.perform(get("/admin/reports")).andExpect(status().isForbidden());
    }

    /** Kiểm thử: Lễ tân: xác nhận đơn, nhận phòng, thêm dịch vụ, trả phòng, thu tiền nhiều lần, dọn phòng. */
    @Test
    @WithUserDetails("letan")
    @DisplayName("Lễ tân: xác nhận đơn, nhận phòng, thêm dịch vụ, trả phòng, thu tiền nhiều lần, dọn phòng")
    void receptionistFrontDeskFlow() throws Exception {
        // xác nhận đơn trực tuyến đang chờ
        Booking pending = bookingRepository.findByStatusOrderByCheckInDateAsc(BookingStatus.PENDING).get(0);
        mvc.perform(post("/staff/bookings/" + pending.getId() + "/confirm").with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(bookingRepository.findById(pending.getId()).orElseThrow().getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        // nhận phòng cho khách đến hôm nay (có đổi phòng không hợp lệ trước)
        Booking arrival = bookingRepository.findByCheckInDateAndStatusOrderByIdAsc(today, BookingStatus.CONFIRMED).get(0);
        BookingRoom line = arrival.getBookingRooms().get(0);
        mvc.perform(get("/staff/bookings/" + arrival.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Xác nhận nhận phòng")));
        mvc.perform(post("/staff/bookings/" + arrival.getId() + "/check-in").with(csrf())
                        .param("idCardNo", arrival.getCustomer().getIdCardNo())
                        .param("bookingRoomIds", line.getId().toString()).param("roomIds", line.getRoom().getId().toString()))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("success"));
        Booking checkedIn = bookingRepository.findById(arrival.getId()).orElseThrow();
        assertThat(checkedIn.getStatus()).isEqualTo(BookingStatus.CHECKED_IN);
        assertThat(checkedIn.getBookingRooms().get(0).getRoom().getStatus()).isEqualTo(RoomStatus.OCCUPIED);

        // ghi nhận dịch vụ
        ExtraService breakfast = serviceRepository.findByActiveTrueOrderByNameAsc().get(0);
        mvc.perform(post("/staff/bookings/" + arrival.getId() + "/services").with(csrf())
                        .param("serviceId", breakfast.getId().toString()).param("quantity", "2"))
                .andExpect(status().is3xxRedirection());
        assertThat(bookingRepository.findById(arrival.getId()).orElseThrow().getServiceUsages()).hasSize(1);

        // trả phòng cho khách đi hôm nay → hóa đơn
        Booking departing = bookingRepository.findByCheckOutDateAndStatusOrderByIdAsc(today, BookingStatus.CHECKED_IN).get(0);
        MvcResult result = mvc.perform(post("/staff/bookings/" + departing.getId() + "/check-out").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("/staff/invoices/*")).andReturn();
        Invoice invoice = invoiceRepository.findByBookingId(departing.getId()).orElseThrow();
        assertThat(result.getResponse().getRedirectedUrl()).isEqualTo("/staff/invoices/" + invoice.getId());
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.UNPAID);
        assertThat(invoice.getDiscountAmount()).isPositive(); // đơn này dùng mã GIAM10
        mvc.perform(get("/staff/invoices/" + invoice.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ghi nhận thanh toán")));

        // thu 1.000.000 tiền mặt, phần còn lại chuyển khoản
        mvc.perform(post("/staff/invoices/" + invoice.getId() + "/payments").with(csrf())
                        .param("method", "CASH").param("amount", "1000000").param("cashReceived", "1000000"))
                .andExpect(flash().attributeExists("success"));
        String remaining = invoiceRepository.findById(invoice.getId()).orElseThrow().getRemainingAmount().toPlainString();
        mvc.perform(post("/staff/invoices/" + invoice.getId() + "/payments").with(csrf())
                        .param("method", "TRANSFER").param("amount", remaining).param("transactionRef", "FT26111500001"))
                .andExpect(flash().attributeExists("success"));
        assertThat(invoiceRepository.findById(invoice.getId()).orElseThrow().getStatus()).isEqualTo(InvoiceStatus.PAID);
        assertThat(room(departing.getBookingRooms().get(0).getRoom().getRoomNumber()).getStatus()).isEqualTo(RoomStatus.CLEANING);

        // dọn xong phòng → sẵn sàng
        Room cleaned = departing.getBookingRooms().get(0).getRoom();
        mvc.perform(post("/staff/rooms/" + cleaned.getId() + "/ready").with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(room(cleaned.getRoomNumber()).getStatus()).isEqualTo(RoomStatus.AVAILABLE);
    }

    /** Kiểm thử: Lễ tân: hệ thống chặn nhận phòng thiếu CCCD và thu tiền mặt không đủ. */
    @Test
    @WithUserDetails("letan")
    @DisplayName("Lễ tân: hệ thống chặn nhận phòng thiếu CCCD và thu tiền mặt không đủ")
    void frontDeskValidation() throws Exception {
        Booking arrival = bookingRepository.findByCheckInDateAndStatusOrderByIdAsc(today, BookingStatus.CONFIRMED).get(0);
        mvc.perform(post("/staff/bookings/" + arrival.getId() + "/check-in").with(csrf()).param("idCardNo", " "))
                .andExpect(flash().attribute("error", containsString("CCCD")));
        Booking future = bookingRepository.findByStatusOrderByCheckInDateAsc(BookingStatus.CONFIRMED).stream()
                .filter(b -> b.getCheckInDate().isAfter(today)).findFirst().orElseThrow();
        mvc.perform(post("/staff/bookings/" + future.getId() + "/check-in").with(csrf())
                        .param("idCardNo", future.getCustomer().getIdCardNo()))
                .andExpect(flash().attribute("error", containsString("Chưa đến ngày")));
    }

    /** Kiểm thử: Lễ tân: tiền khách đưa ít hơn số tiền thanh toán thì bị từ chối. */
    @Test
    @WithUserDetails("letan")
    @DisplayName("Lễ tân: tiền khách đưa ít hơn số tiền thanh toán thì bị từ chối")
    void cashPaymentValidation() throws Exception {
        Booking departing = bookingRepository.findByCheckOutDateAndStatusOrderByIdAsc(today, BookingStatus.CHECKED_IN).get(0);
        mvc.perform(post("/staff/bookings/" + departing.getId() + "/check-out").with(csrf())).andExpect(status().is3xxRedirection());
        Invoice invoice = invoiceRepository.findByBookingId(departing.getId()).orElseThrow();
        mvc.perform(post("/staff/invoices/" + invoice.getId() + "/payments").with(csrf())
                        .param("method", "CASH").param("amount", "1000000").param("cashReceived", "500000"))
                .andExpect(flash().attribute("error", containsString("nhỏ hơn")));
    }

    /** Kiểm thử: Lễ tân: đặt phòng tại quầy cho khách mới (đơn được xác nhận ngay). */
    @Test
    @WithUserDetails("letan")
    @DisplayName("Lễ tân: đặt phòng tại quầy cho khách mới (đơn được xác nhận ngay)")
    void walkInBooking() throws Exception {
        Room room = room("104");
        MvcResult result = mvc.perform(post("/staff/bookings").with(csrf())
                        .param("checkInDate", today.plusDays(30).toString()).param("checkOutDate", today.plusDays(32).toString())
                        .param("newCustomerName", "Hoàng Văn Mới").param("newCustomerPhone", "0911222333")
                        .param("newCustomerIdCard", "001200009999").param("numGuests", "2").param("roomIds", room.getId().toString()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("/staff/bookings/*")).andReturn();
        String location = result.getResponse().getRedirectedUrl();
        Booking booking = bookingRepository.findById(Long.valueOf(location.substring(location.lastIndexOf('/') + 1))).orElseThrow();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.isWalkIn()).isTrue();
        assertThat(booking.getCustomer().getFullName()).isEqualTo("Hoàng Văn Mới");
        assertThat(booking.getCustomer().hasAccount()).isFalse();
    }

    // ================================================================ quản lý

    /** Kiểm thử: Quản lý: mọi trang quản trị hiển thị được. */
    @Test
    @WithUserDetails("quanly")
    @DisplayName("Quản lý: mọi trang quản trị hiển thị được")
    void managerPages() throws Exception {
        Long typeId = roomTypeRepository.findAllByOrderByBasePriceAsc().get(0).getId();
        Long roomId = room("101").getId();
        Long serviceId = serviceRepository.findAllByOrderByNameAsc().get(0).getId();
        Long promotionId = promotionRepository.findAllByOrderByValidToDesc().get(0).getId();
        for (String url : new String[]{"/admin", "/admin/reports", "/admin/reports?days=7", "/admin/reports?days=90",
                "/admin/room-types", "/admin/room-types/new", "/admin/room-types/" + typeId + "/edit",
                "/admin/rooms", "/admin/rooms/" + roomId + "/edit", "/admin/amenities",
                "/admin/services", "/admin/services/" + serviceId + "/edit",
                "/admin/promotions", "/admin/promotions/" + promotionId + "/edit",
                "/admin/employees", "/admin/reviews", "/staff", "/staff/rooms"}) {
            mvc.perform(get(url)).andExpect(url.equals("/admin") ? status().is3xxRedirection() : status().isOk());
        }
    }

    /** Kiểm thử: Quản lý: thêm/sửa/xóa danh mục, tạo nhân viên, ẩn đánh giá, khóa tài khoản. */
    @Test
    @WithUserDetails("quanly")
    @DisplayName("Quản lý: thêm/sửa/xóa danh mục, tạo nhân viên, ẩn đánh giá, khóa tài khoản")
    void managerCrud() throws Exception {
        // loại phòng + tiện nghi
        mvc.perform(post("/admin/amenities").with(csrf()).param("name", "Máy sấy tóc")).andExpect(flash().attributeExists("success"));
        mvc.perform(post("/admin/room-types/save").with(csrf()).param("name", "Superior").param("basePrice", "1000000")
                        .param("capacity", "2").param("description", "Phòng mới").param("imageUrl", "/images/deluxe.svg"))
                .andExpect(redirectedUrl("/admin/room-types"));
        RoomType superior = roomTypeRepository.findAllByOrderByBasePriceAsc().stream()
                .filter(t -> t.getName().equals("Superior")).findFirst().orElseThrow();

        // phòng
        mvc.perform(post("/admin/rooms/save").with(csrf()).param("roomNumber", "501").param("floor", "5")
                        .param("roomTypeId", superior.getId().toString()))
                .andExpect(redirectedUrl("/admin/rooms"));
        assertThat(roomRepository.existsByRoomNumberIgnoreCase("501")).isTrue();

        // dịch vụ
        mvc.perform(post("/admin/services/save").with(csrf()).param("name", "Trông trẻ").param("unit", "giờ").param("unitPrice", "80000"))
                .andExpect(redirectedUrl("/admin/services"));
        ExtraService babysit = serviceRepository.findAllByOrderByNameAsc().stream()
                .filter(s -> s.getName().equals("Trông trẻ")).findFirst().orElseThrow();
        mvc.perform(post("/admin/services/" + babysit.getId() + "/toggle").with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(babysit.isActive()).isFalse();
        mvc.perform(post("/admin/services/" + babysit.getId() + "/delete").with(csrf())).andExpect(flash().attributeExists("success"));

        // khuyến mãi
        mvc.perform(post("/admin/promotions/save").with(csrf()).param("code", "he2026").param("description", "Hè")
                        .param("discountType", "PERCENT").param("discountValue", "15")
                        .param("validFrom", today.toString()).param("validTo", today.plusDays(30).toString()))
                .andExpect(redirectedUrl("/admin/promotions"));
        assertThat(promotionRepository.findByCodeIgnoreCase("HE2026")).isPresent();

        // nhân viên
        mvc.perform(post("/admin/employees").with(csrf()).param("role", "RECEPTIONIST").param("employeeCode", "nv009")
                        .param("fullName", "Đinh Thị Mới").param("phone", "0909090909").param("username", "letan9")
                        .param("password", "123456").param("hireDate", today.toString()))
                .andExpect(redirectedUrl("/admin/employees"));
        assertThat(userRepository.findByUsername("letan9")).isPresent();

        // đánh giá
        Review review = reviewRepository.findByHiddenFalseOrderByCreatedAtDesc().get(0);
        mvc.perform(post("/admin/reviews/" + review.getId() + "/hide").with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(reviewRepository.findById(review.getId()).orElseThrow().isHidden()).isTrue();

        // khóa tài khoản khách → không đăng nhập được
        Customer khach02 = customer("khach02");
        mvc.perform(post("/admin/users/" + khach02.getId() + "/lock").with(csrf())
                        .header("Referer", "http://localhost/staff/customers/" + khach02.getId()))
                .andExpect(redirectedUrl("http://localhost/staff/customers/" + khach02.getId()));
        assertThat(customer("khach02").getStatus()).isEqualTo(UserStatus.LOCKED);
        mvc.perform(formLogin("/login").user("khach02").password("123456")).andExpect(redirectedUrl("/login?locked"));
    }

    /** Kiểm thử: Quản lý: dữ liệu không hợp lệ bị từ chối kèm thông báo. */
    @Test
    @WithUserDetails("quanly")
    @DisplayName("Quản lý: dữ liệu không hợp lệ bị từ chối kèm thông báo")
    void managerValidation() throws Exception {
        mvc.perform(post("/admin/room-types/save").with(csrf()).param("name", "standard").param("basePrice", "1")
                        .param("capacity", "2"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("đã tồn tại")));
        mvc.perform(post("/admin/rooms/" + room("101").getId() + "/delete").with(csrf()))
                .andExpect(flash().attribute("error", containsString("lịch sử")));
        Long standardId = room("101").getRoomType().getId();
        mvc.perform(post("/admin/room-types/" + standardId + "/delete").with(csrf()))
                .andExpect(flash().attribute("error", containsString("không thể xóa")));
        mvc.perform(post("/admin/promotions/save").with(csrf()).param("code", "SAI").param("discountType", "PERCENT")
                        .param("discountValue", "150").param("validFrom", today.toString()).param("validTo", today.toString()))
                .andExpect(status().isOk()).andExpect(content().string(containsString("100%")));
        Long myId = userRepository.findByUsername("quanly").orElseThrow().getId();
        mvc.perform(post("/admin/users/" + myId + "/lock").with(csrf()))
                .andExpect(flash().attribute("error", containsString("tự khóa")));
    }
}
