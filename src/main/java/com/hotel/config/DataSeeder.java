package com.hotel.config;

import com.hotel.model.Amenity;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.DiscountType;
import com.hotel.model.ExtraService;
import com.hotel.model.Invoice;
import com.hotel.model.Manager;
import com.hotel.model.Payment;
import com.hotel.model.PaymentFactory;
import com.hotel.model.PaymentMethod;
import com.hotel.model.Promotion;
import com.hotel.model.Receptionist;
import com.hotel.model.Review;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.model.ServiceUsage;
import com.hotel.repository.AmenityRepository;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.CustomerRepository;
import com.hotel.repository.EmployeeRepository;
import com.hotel.repository.ExtraServiceRepository;
import com.hotel.repository.InvoiceRepository;
import com.hotel.repository.PromotionRepository;
import com.hotel.repository.ReviewRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.RoomTypeRepository;
import com.hotel.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Nạp dữ liệu mẫu khi CSDL còn trống để demo ngay sau khi chạy.
 * Mọi ngày tháng tính tương đối theo hôm nay, nên lúc nào demo cũng có khách đến / đi trong ngày.
 * Tất cả tài khoản demo dùng mật khẩu 123456.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    /** Ghi log ra màn hình khi ứng dụng chạy. */
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    /** Mật khẩu chung của các tài khoản demo. */
    public static final String DEMO_PASSWORD = "123456";

    /** Truy cập bảng users (mọi người dùng). */
    private final UserRepository userRepository;
    /** Truy cập khách hàng trong bảng users. */
    private final CustomerRepository customerRepository;
    /** Truy cập nhân viên trong bảng users. */
    private final EmployeeRepository employeeRepository;
    /** Truy cập bảng amenities (tiện nghi). */
    private final AmenityRepository amenityRepository;
    /** Truy cập bảng room_types (loại phòng). */
    private final RoomTypeRepository roomTypeRepository;
    /** Truy cập bảng rooms (phòng). */
    private final RoomRepository roomRepository;
    /** Truy cập bảng services (dịch vụ). */
    private final ExtraServiceRepository extraServiceRepository;
    /** Truy cập bảng promotions (khuyến mãi). */
    private final PromotionRepository promotionRepository;
    /** Truy cập bảng bookings (đơn đặt phòng). */
    private final BookingRepository bookingRepository;
    /** Truy cập bảng invoices (hóa đơn). */
    private final InvoiceRepository invoiceRepository;
    /** Truy cập bảng reviews (đánh giá). */
    private final ReviewRepository reviewRepository;
    /** Bộ mã hóa mật khẩu BCrypt. */
    private final PasswordEncoder passwordEncoder;
    /** Có nạp dữ liệu mẫu hay không (cấu hình app.seed.enabled). */
    private final boolean enabled;

    /** Ngày chạy ứng dụng; mọi ngày trong dữ liệu mẫu tính tương đối theo ngày này. */
    private LocalDate today;
    /** Chuỗi băm của mật khẩu demo, tính một lần rồi dùng lại. */
    private String passwordHash;
    /** Tài khoản lễ tân mẫu, dùng làm người tạo đơn và thu tiền. */
    private Receptionist receptionist;
    /** Các phòng mẫu theo số phòng. */
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    /** Các dịch vụ mẫu theo khóa ngắn (breakfast, laundry...). */
    private final Map<String, ExtraService> services = new LinkedHashMap<>();
    /** Các mã khuyến mãi mẫu theo mã. */
    private final Map<String, Promotion> promotions = new LinkedHashMap<>();
    /** Bộ đếm để sinh mã chuẩn chi, mã giao dịch mẫu không trùng. */
    private int sequence = 1000;

    /**
     * Khởi tạo; Spring tiêm các repository, bộ mã hóa mật khẩu và cờ bật/tắt nạp dữ liệu.
     *
     * @param userRepository truy cập bảng users
     * @param customerRepository truy cập khách hàng
     * @param employeeRepository truy cập nhân viên
     * @param amenityRepository truy cập tiện nghi
     * @param roomTypeRepository truy cập loại phòng
     * @param roomRepository truy cập phòng
     * @param extraServiceRepository truy cập dịch vụ
     * @param promotionRepository truy cập khuyến mãi
     * @param bookingRepository truy cập đơn đặt phòng
     * @param invoiceRepository truy cập hóa đơn
     * @param reviewRepository truy cập đánh giá
     * @param passwordEncoder bộ mã hóa mật khẩu BCrypt
     * @param enabled giá trị app.seed.enabled trong application.properties; false thì không nạp dữ liệu mẫu
     */
    public DataSeeder(UserRepository userRepository, CustomerRepository customerRepository,
                      EmployeeRepository employeeRepository, AmenityRepository amenityRepository,
                      RoomTypeRepository roomTypeRepository, RoomRepository roomRepository,
                      ExtraServiceRepository extraServiceRepository, PromotionRepository promotionRepository,
                      BookingRepository bookingRepository, InvoiceRepository invoiceRepository,
                      ReviewRepository reviewRepository, PasswordEncoder passwordEncoder,
                      @Value("${app.seed.enabled:true}") boolean enabled) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.amenityRepository = amenityRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.extraServiceRepository = extraServiceRepository;
        this.promotionRepository = promotionRepository;
        this.bookingRepository = bookingRepository;
        this.invoiceRepository = invoiceRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
    }

    /**
     * Chạy một lần khi ứng dụng khởi động: nếu CSDL còn trống thì nạp tài khoản, loại phòng, phòng, dịch vụ, khuyến
     * mãi, lịch sử lưu trú và các tình huống demo của ngày hôm nay.
     *
     * @param args tham số dòng lệnh (không dùng)
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || userRepository.count() > 0) {
            return;
        }
        today = LocalDate.now();
        passwordHash = passwordEncoder.encode(DEMO_PASSWORD);

        // ---------------------------------------------------------------- nhân viên
        Manager manager = new Manager("Phạm Minh Quân", "0901000001", "quanly@thanhbinhhotel.vn", "NV001",
                today.minusYears(3));
        manager.setAccount("quanly", passwordHash);
        receptionist = new Receptionist("Lê Thu Hà", "0901000002", "letan@thanhbinhhotel.vn", "NV002",
                today.minusYears(1));
        receptionist.setAccount("letan", passwordHash);
        Receptionist receptionist2 = new Receptionist("Trần Quốc Bảo", "0901000003", "letan2@thanhbinhhotel.vn",
                "NV003", today.minusMonths(4));
        receptionist2.setAccount("letan2", passwordHash);
        employeeRepository.saveAll(List.of(manager, receptionist, receptionist2));

        // ---------------------------------------------------------------- khách hàng
        Customer an = account(new Customer("Nguyễn Văn An", "0912345678", "an.nguyen@gmail.com", "001099001234"), "khach01");
        Customer binh = account(new Customer("Trần Thị Bình", "0923456789", "binh.tran@gmail.com", "001199002345"), "khach02");
        Customer cuong = account(new Customer("Lê Hoàng Cường", "0934567890", "cuong.le@gmail.com", "001098003456"), "khach03");
        Customer hoa = new Customer("Đỗ Thị Hoa", "0945678901", null, "001197004567");
        Customer khanh = new Customer("Bùi Văn Khánh", "0956789012", null, "001096005678");
        Customer tung = new Customer("Ngô Thanh Tùng", "0967890123", "tung.ngo@yahoo.com", "001095006789");
        Customer lan = new Customer("Vũ Thị Lan", "0978901234", null, "001194007890");
        Customer huy = new Customer("Đặng Quốc Huy", "0989012345", null, "001093008901");
        Customer mai = new Customer("Phan Thị Mai", "0990123456", "mai.phan@gmail.com", "001192009012");
        customerRepository.saveAll(List.of(an, binh, cuong, hoa, khanh, tung, lan, huy, mai));
        List<Customer> historyGuests = List.of(an, binh, cuong, hoa, khanh, tung, lan, huy, mai);

        // ---------------------------------------------------------------- tiện nghi, loại phòng, phòng
        Map<String, Amenity> am = new LinkedHashMap<>();
        for (String name : List.of("Wi-Fi miễn phí", "Điều hòa", "TV màn hình phẳng", "Minibar", "Bồn tắm",
                "Ban công", "Két sắt")) {
            am.put(name, amenityRepository.save(new Amenity(name)));
        }
        RoomType standard = roomType("Standard", "Phòng tiêu chuẩn 22 m², 1 giường đôi, cửa sổ nhìn ra phố. "
                + "Phù hợp cho cặp đôi hoặc khách công tác.", 800_000, 2, "/images/standard.svg",
                am, "Wi-Fi miễn phí", "Điều hòa", "TV màn hình phẳng");
        RoomType deluxe = roomType("Deluxe", "Phòng 30 m², 1 giường đôi và 1 giường đơn, có ban công riêng "
                + "và minibar.", 1_200_000, 3, "/images/deluxe.svg",
                am, "Wi-Fi miễn phí", "Điều hòa", "TV màn hình phẳng", "Minibar", "Ban công");
        RoomType family = roomType("Family", "Phòng gia đình 40 m², 2 giường đôi, bồn tắm, rộng rãi cho "
                + "gia đình có trẻ nhỏ.", 1_800_000, 4, "/images/family.svg",
                am, "Wi-Fi miễn phí", "Điều hòa", "TV màn hình phẳng", "Minibar", "Bồn tắm");
        RoomType suite = roomType("Suite", "Căn suite 55 m² có phòng khách riêng, bồn tắm, két sắt và "
                + "tầm nhìn toàn cảnh thành phố.", 2_500_000, 4, "/images/suite.svg",
                am, "Wi-Fi miễn phí", "Điều hòa", "TV màn hình phẳng", "Minibar", "Bồn tắm", "Ban công", "Két sắt");
        for (String no : List.of("101", "102", "103", "104")) {
            room(no, 1, standard);
        }
        for (String no : List.of("201", "202", "203")) {
            room(no, 2, deluxe);
        }
        room("301", 3, family);
        room("302", 3, family);
        room("303", 3, deluxe);
        room("401", 4, suite);
        room("402", 4, suite);

        // ---------------------------------------------------------------- dịch vụ, khuyến mãi
        service("breakfast", "Ăn sáng buffet", "suất", 150_000);
        service("laundry", "Giặt ủi", "kg", 50_000);
        service("water", "Nước suối minibar", "chai", 20_000);
        service("airport", "Đưa đón sân bay", "lượt", 350_000);
        service("spa", "Spa & massage", "lượt", 450_000);
        service("motorbike", "Thuê xe máy", "ngày", 150_000);
        ExtraService bicycle = extraServiceRepository.save(new ExtraService("Thuê xe đạp", "ngày", new BigDecimal("50000")));
        bicycle.toggleActive();

        promotions.put("GIAM10", promotionRepository.save(new Promotion("GIAM10", "Giảm 10% cho mọi đơn đặt phòng",
                DiscountType.PERCENT, new BigDecimal("10"), today.minusDays(30), today.plusDays(60))));
        promotions.put("GIAM200K", promotionRepository.save(new Promotion("GIAM200K", "Giảm 200.000 đ cho đơn bất kỳ",
                DiscountType.FIXED_AMOUNT, new BigDecimal("200000"), today.minusDays(10), today.plusDays(30))));
        promotionRepository.save(new Promotion("TET2026", "Ưu đãi Tết (đã hết hạn)",
                DiscountType.PERCENT, new BigDecimal("15"), today.minusDays(120), today.minusDays(60)));
        Promotion vip = promotionRepository.save(new Promotion("VIP20", "Giảm 20% cho khách VIP (đang tắt)",
                DiscountType.PERCENT, new BigDecimal("20"), today, today.plusDays(90)));
        vip.toggleActive();

        // ---------------------------------------------------------------- lịch sử lưu trú (để có thống kê)
        List<Booking> history = seedHistory(historyGuests);
        seedOlderMonths(historyGuests);

        // Đánh giá trên các lượt lưu trú đã trả phòng
        review(latestOf(history, binh), 4, "Vị trí thuận tiện, bữa sáng ngon. Wi-Fi hơi chậm vào buổi tối.");
        review(latestOf(history, cuong), 1, "Liên hệ zalo 0909xxxxxx để đặt phòng giá rẻ hơn ở khách sạn khác!!!");
        review(latestOf(history, hoa), 5, "Phòng sạch sẽ, nhân viên lễ tân rất nhiệt tình. Sẽ quay lại!");
        review(latestOf(history, tung), 5, "Phòng gia đình rộng rãi, các bé rất thích. Giá hợp lý.");
        review(latestOf(history, lan), 3, "Phòng ổn nhưng cách âm chưa tốt, buổi sáng hơi ồn.");
        review(secondLatestOf(history, an), 5, "Lần thứ hai ở đây, vẫn hài lòng như lần đầu.");
        // Đơn gần nhất của khách01 để trống đánh giá: dùng để demo chức năng đánh giá.

        // ---------------------------------------------------------------- tình huống demo hôm nay
        // Khách đã trả phòng sáng nay: phòng 103 đang dọn, có doanh thu trong ngày
        Booking checkedOutToday = stay(khanh, "103", today.minusDays(3), today, 1, null);
        addServiceUsage(checkedOutToday, "breakfast", 3, today.minusDays(2));
        finish(checkedOutToday, PaymentMethod.CASH, false);

        // Đang ở: đơn tại quầy (phòng 202) và khách sẽ trả phòng hôm nay (phòng 301)
        Booking inHouse = confirmed(hoa, today.minusDays(1), today.plusDays(2), 2, null, "202");
        inHouse.setCreatedBy(receptionist);
        inHouse.checkIn(today);
        addServiceUsage(inHouse, "breakfast", 2, today);
        addServiceUsage(inHouse, "water", 3, today);

        Booking departing = confirmed(binh, today.minusDays(2), today, 3, promotions.get("GIAM10"), "301");
        departing.checkIn(today.minusDays(2));
        addServiceUsage(departing, "laundry", 3, today.minusDays(1));
        addServiceUsage(departing, "spa", 1, today.minusDays(1));

        // Khách đến hôm nay (đã xác nhận, có mã giảm giá) -> demo nhận phòng
        confirmed(an, today, today.plusDays(2), 2, promotions.get("GIAM10"), "102");

        // Đơn trực tuyến chờ xác nhận, đơn tương lai và đơn đã hủy
        pending(cuong, today.plusDays(3), today.plusDays(5), 2, null, "201");
        pending(an, today.plusDays(7), today.plusDays(9), 3, promotions.get("GIAM200K"), "401");
        confirmed(binh, today.plusDays(10), today.plusDays(12), 2, null, "303");
        Booking cancelled = pending(an, today.plusDays(1), today.plusDays(3), 1, null, "104");
        cancelled.cancel();

        // Phòng 402 đang bảo trì
        rooms.get("402").markMaintenance();

        bookingRepository.flush();
        log.info("Đã nạp dữ liệu mẫu: {} đơn đặt phòng, {} phòng. Tài khoản demo: quanly / letan / khach01, mật khẩu {}",
                bookingRepository.count(), roomRepository.count(), DEMO_PASSWORD);
    }

    // ==================================================================== lịch sử

    /** Mỗi phòng có các lượt lưu trú nối tiếp nhau trong khoảng 75 ngày trước (kết thúc trước hôm nay 4 ngày). */
    private List<Booking> seedHistory(List<Customer> guests) {
        List<Booking> result = new ArrayList<>();
        List<String> numbers = new ArrayList<>(rooms.keySet());
        int g = 0;
        for (int k = 0; k < numbers.size(); k++) {
            String number = numbers.get(k);
            LocalDate checkOut = today.minusDays(4 + (k % 3));
            int j = 0;
            while (true) {
                int nights = 1 + ((k + j) % 3);
                LocalDate checkIn = checkOut.minusDays(nights);
                if (checkIn.isBefore(today.minusDays(75))) {
                    break;
                }
                Customer guest = guests.get(g++ % guests.size());
                Promotion promo = (j % 4 == 1 && !checkIn.isBefore(today.minusDays(30))) ? promotions.get("GIAM10") : null;
                int capacity = rooms.get(number).getRoomType().getCapacity();
                Booking booking = stay(guest, number, checkIn, checkOut, Math.min(capacity, 1 + (j % 2)), promo);
                if ((k + j) % 2 == 0) {
                    addServiceUsage(booking, "breakfast", nights * booking.getNumGuests(), checkIn.plusDays(1));
                }
                if ((k + j) % 5 == 0) {
                    addServiceUsage(booking, "laundry", 2, checkIn);
                }
                if ((k + j) % 7 == 0) {
                    addServiceUsage(booking, "airport", 1, checkIn);
                }
                PaymentMethod method = PaymentMethod.values()[(k + j) % 3];
                finish(booking, method, (k + j) % 6 == 0);
                result.add(booking);
                int gap = 1 + ((k * 7 + j * 3) % 4);
                checkOut = checkIn.minusDays(gap);
                j++;
            }
        }
        return result;
    }

    /** Vài lượt lưu trú rải rác ở các tháng trước để biểu đồ doanh thu theo tháng có dữ liệu. */
    private void seedOlderMonths(List<Customer> guests) {
        List<String> numbers = new ArrayList<>(rooms.keySet());
        int g = 3;
        for (int m = 3; m <= 11; m++) {
            LocalDate base = today.minusMonths(m).withDayOfMonth(5);
            int count = 4 + (m % 4) * 2;
            for (int i = 0; i < count; i++) {
                String number = numbers.get((m + i * 5) % numbers.size());
                LocalDate checkIn = base.plusDays(i * 2L);
                if (checkIn.plusDays(2).isAfter(today.minusDays(76))) {
                    continue; // tránh chồng lên giai đoạn của seedHistory()
                }
                Booking booking = stay(guests.get(g++ % guests.size()), number, checkIn, checkIn.plusDays(2), 2, null);
                if (i % 2 == 0) {
                    addServiceUsage(booking, "breakfast", 4, checkIn.plusDays(1));
                }
                finish(booking, PaymentMethod.values()[i % 3], false);
            }
        }
    }

    // ==================================================================== tiện ích tạo dữ liệu

    /**
     * Gán tên đăng nhập và mật khẩu demo cho khách hàng mẫu.
     *
     * @param customer khách hàng
     * @param username tên đăng nhập
     * @return chính khách hàng đó
     */
    private Customer account(Customer customer, String username) {
        customer.setAccount(username, passwordHash);
        return customer;
    }

    /**
     * Tạo và lưu một loại phòng mẫu kèm các tiện nghi.
     *
     * @param name tên loại phòng
     * @param description mô tả
     * @param price giá một đêm
     * @param capacity số khách tối đa
     * @param image đường dẫn ảnh
     * @param amenities bảng tiện nghi đã tạo, tra theo tên
     * @param amenityNames tên các tiện nghi của loại phòng
     * @return loại phòng đã lưu
     */
    private RoomType roomType(String name, String description, long price, int capacity, String image,
                              Map<String, Amenity> amenities, String... amenityNames) {
        RoomType type = new RoomType(name, description, BigDecimal.valueOf(price), capacity, image);
        for (String a : amenityNames) {
            type.addAmenity(amenities.get(a));
        }
        return roomTypeRepository.save(type);
    }

    /**
     * Tạo, lưu một phòng mẫu và ghi vào bảng rooms để dùng lại.
     *
     * @param number số phòng
     * @param floor tầng
     * @param type loại phòng
     */
    private void room(String number, int floor, RoomType type) {
        rooms.put(number, roomRepository.save(new Room(number, floor, type)));
    }

    /**
     * Tạo, lưu một dịch vụ mẫu và ghi vào bảng services theo khóa ngắn.
     *
     * @param key khóa ngắn, ví dụ breakfast
     * @param name tên dịch vụ
     * @param unit đơn vị tính
     * @param price đơn giá
     */
    private void service(String key, String name, String unit, long price) {
        services.put(key, extraServiceRepository.save(new ExtraService(name, unit, BigDecimal.valueOf(price))));
    }

    /**
     * Dựng một đơn mẫu (chưa lưu) với các phòng theo số phòng; thời điểm tạo đơn đặt 3 ngày trước ngày nhận phòng.
     *
     * @param customer khách hàng
     * @param in ngày nhận phòng
     * @param out ngày trả phòng
     * @param guests số khách
     * @param promo mã khuyến mãi, có thể NULL
     * @param roomNumbers các số phòng
     * @return đơn chưa lưu
     */
    private Booking newBooking(Customer customer, LocalDate in, LocalDate out, int guests, Promotion promo,
                               String... roomNumbers) {
        Booking booking = new Booking(customer, in, out, guests);
        booking.setPromotion(promo);
        booking.setCreatedAt(in.minusDays(3).atTime(LocalTime.of(9, 30)).isAfter(LocalDateTime.now())
                ? LocalDateTime.now().minusHours(2) : in.minusDays(3).atTime(LocalTime.of(9, 30)));
        for (String number : roomNumbers) {
            Room room = rooms.get(number);
            booking.addRoom(room, room.getRoomType().getBasePrice());
        }
        return booking;
    }

    /**
     * Tạo và lưu một đơn mẫu ở trạng thái Chờ xác nhận.
     *
     * @param customer khách hàng
     * @param in ngày nhận phòng
     * @param out ngày trả phòng
     * @param guests số khách
     * @param promo mã khuyến mãi, có thể NULL
     * @param roomNumbers các số phòng
     * @return đơn đã lưu
     */
    private Booking pending(Customer customer, LocalDate in, LocalDate out, int guests, Promotion promo,
                            String... roomNumbers) {
        return bookingRepository.save(newBooking(customer, in, out, guests, promo, roomNumbers));
    }

    /**
     * Tạo và lưu một đơn mẫu đã được xác nhận.
     *
     * @param customer khách hàng
     * @param in ngày nhận phòng
     * @param out ngày trả phòng
     * @param guests số khách
     * @param promo mã khuyến mãi, có thể NULL
     * @param roomNumbers các số phòng
     * @return đơn đã lưu
     */
    private Booking confirmed(Customer customer, LocalDate in, LocalDate out, int guests, Promotion promo,
                              String... roomNumbers) {
        Booking booking = newBooking(customer, in, out, guests, promo, roomNumbers);
        booking.confirm();
        return bookingRepository.save(booking);
    }

    /** Lượt lưu trú đã nhận phòng (chưa trả phòng); gọi finish() để trả phòng. */
    private Booking stay(Customer customer, String roomNumber, LocalDate in, LocalDate out, int guests, Promotion promo) {
        Booking booking = confirmed(customer, in, out, guests, promo, roomNumber);
        if (sequence++ % 3 == 0) {
            booking.setCreatedBy(receptionist);
        }
        booking.checkIn(in);
        return booking;
    }

    /**
     * Ghi một lần dùng dịch vụ mẫu vào đơn, đặt giờ sử dụng 19:15 của ngày cho trước.
     *
     * @param booking đơn đang ở
     * @param serviceKey khóa ngắn của dịch vụ
     * @param quantity số lượng
     * @param day ngày sử dụng
     */
    private void addServiceUsage(Booking booking, String serviceKey, int quantity, LocalDate day) {
        ServiceUsage usage = booking.addService(services.get(serviceKey), quantity);
        usage.setUsedAt(day.atTime(LocalTime.of(19, 15)));
    }

    /** Trả phòng, lập hóa đơn và thanh toán đủ; {@code split}: chia hai lần thanh toán. */
    private void finish(Booking booking, PaymentMethod method, boolean split) {
        booking.checkOut();
        Invoice invoice = new Invoice(booking, receptionist);
        invoice.calculate(booking.getDiscountPolicy());
        LocalDateTime paidAt = booking.getCheckOutDate().atTime(LocalTime.of(11, 0));
        invoice.setIssuedAt(paidAt.minusMinutes(10));
        BigDecimal total = invoice.getTotalAmount();
        if (split && total.compareTo(new BigDecimal("1000000")) > 0) {
            BigDecimal first = new BigDecimal("1000000");
            invoice.addPayment(payment(PaymentMethod.CASH, first, paidAt));
            invoice.addPayment(payment(PaymentMethod.TRANSFER, total.subtract(first), paidAt.plusMinutes(2)));
        } else {
            invoice.addPayment(payment(method, total, paidAt));
        }
        invoiceRepository.save(invoice);
        if (!booking.getCheckOutDate().equals(today)) {
            booking.getBookingRooms().forEach(br -> br.getRoom().markReady());
        }
    }

    /**
     * Tạo một lần thanh toán mẫu theo phương thức, tự sinh tiền khách đưa, 4 số cuối thẻ, mã chuẩn chi hoặc mã giao
     * dịch.
     *
     * @param method phương thức thanh toán
     * @param amount số tiền
     * @param paidAt thời điểm thanh toán
     * @return lần thanh toán
     */
    private Payment payment(PaymentMethod method, BigDecimal amount, LocalDateTime paidAt) {
        sequence++;
        BigDecimal cash = amount.divide(new BigDecimal("100000"), 0, RoundingMode.UP).multiply(new BigDecimal("100000"));
        Payment payment = PaymentFactory.create(method, amount, cash,
                String.valueOf(1000 + (sequence * 37) % 9000), "AP" + (100000 + sequence),
                "FT" + paidAt.toLocalDate().toString().replace("-", "") + sequence);
        payment.setReceivedBy(receptionist);
        payment.setPaidAt(paidAt);
        return payment;
    }

    /**
     * Tạo đánh giá mẫu cho một đơn đã trả phòng, thời điểm đánh giá là 15:00 ngày trả phòng.
     *
     * @param booking đơn đã trả phòng, NULL thì bỏ qua
     * @param rating số sao
     * @param comment nhận xét
     */
    private void review(Booking booking, int rating, String comment) {
        if (booking == null) {
            return;
        }
        Review review = new Review(booking, rating, comment);
        review.setCreatedAt(booking.getCheckOutDate().atTime(LocalTime.of(15, 0)));
        reviewRepository.save(review);
    }

    /**
     * Tìm lượt lưu trú gần nhất chưa có đánh giá của một khách trong lịch sử.
     *
     * @param history các đơn lịch sử
     * @param customer khách hàng
     * @return đơn tìm được hoặc NULL
     */
    private Booking latestOf(List<Booking> history, Customer customer) {
        return history.stream()
                .filter(b -> b.getCustomer() == customer && b.getReview() == null)
                .max((a, b) -> a.getCheckOutDate().compareTo(b.getCheckOutDate()))
                .orElse(null);
    }

    /**
     * Tìm lượt lưu trú gần thứ hai của một khách trong lịch sử.
     *
     * @param history các đơn lịch sử
     * @param customer khách hàng
     * @return đơn tìm được hoặc NULL
     */
    private Booking secondLatestOf(List<Booking> history, Customer customer) {
        return history.stream()
                .filter(b -> b.getCustomer() == customer)
                .sorted((a, b) -> b.getCheckOutDate().compareTo(a.getCheckOutDate()))
                .skip(1)
                .findFirst()
                .orElse(null);
    }

}
