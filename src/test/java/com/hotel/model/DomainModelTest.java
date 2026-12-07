package com.hotel.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Kiểm thử đơn vị cho tầng mô hình (không cần Spring, không cần CSDL). */
class DomainModelTest {

    /** Ngày cố định dùng trong kiểm thử để kết quả không phụ thuộc ngày chạy. */
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 15);

    /**
     * Gán id cho đối tượng mẫu bằng reflection (đối tượng chưa lưu CSDL nên chưa có id).
     *
     * @param entity đối tượng cần gán
     * @param id giá trị id
     * @param <T> kiểu đối tượng
     * @return chính đối tượng đó
     */
    private static <T> T withId(T entity, long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    /**
     * Tạo số tiền BigDecimal cho gọn.
     *
     * @param value số tiền
     * @return số tiền kiểu BigDecimal
     */
    private static BigDecimal vnd(long value) {
        return BigDecimal.valueOf(value);
    }

    /** Loại phòng Deluxe mẫu (giá 1.200.000 đ, 3 khách). */
    private final RoomType deluxe = withId(new RoomType("Deluxe", "Phòng có ban công", vnd(1_200_000), 3, null), 1L);
    /** Loại phòng Standard mẫu (giá 800.000 đ, 2 khách). */
    private final RoomType standard = withId(new RoomType("Standard", "Phòng tiêu chuẩn", vnd(800_000), 2, null), 2L);
    /** Khách hàng mẫu. */
    private final Customer customer = withId(new Customer("Nguyễn Văn An", "0912345678", "an@example.com", "001099001234"), 10L);

    /**
     * Tạo đơn mẫu với các phòng cho trước, giá lấy theo giá loại phòng.
     *
     * @param in ngày nhận phòng
     * @param out ngày trả phòng
     * @param guests số khách
     * @param rooms các phòng
     * @return đơn mẫu
     */
    private Booking booking(LocalDate in, LocalDate out, int guests, Room... rooms) {
        Booking booking = new Booking(customer, in, out, guests);
        for (Room room : rooms) {
            booking.addRoom(room, room.getRoomType().getBasePrice());
        }
        return booking;
    }

    /** Kiểm thử: Số đêm, tiền phòng và sức chứa của đơn nhiều phòng. */
    @Test
    @DisplayName("Số đêm, tiền phòng và sức chứa của đơn nhiều phòng")
    void nightsTotalsAndCapacity() {
        Room r201 = withId(new Room("201", 2, deluxe), 201L);
        Room r101 = withId(new Room("101", 1, standard), 101L);
        Booking b = booking(TODAY, TODAY.plusDays(3), 4, r201, r101);

        assertThat(b.getNights()).isEqualTo(3);
        assertThat(b.calculateRoomTotal()).isEqualByComparingTo(vnd(3 * (1_200_000 + 800_000)));
        assertThat(b.getTotalCapacity()).isEqualTo(5);
        assertThat(b.getRoomNumbers()).isEqualTo("201, 101");
        assertThatThrownBy(() -> b.addRoom(r201, vnd(1)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("đã có trong đơn");
    }

    /** Kiểm thử: Ngày trả phòng phải sau ngày nhận phòng. */
    @Test
    @DisplayName("Ngày trả phòng phải sau ngày nhận phòng")
    void invalidDatesRejected() {
        assertThatThrownBy(() -> new Booking(customer, TODAY, TODAY, 1)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> new Booking(customer, TODAY, TODAY.plusDays(1), 0)).isInstanceOf(BusinessException.class);
    }

    /** Kiểm thử: Vòng đời đơn: chờ xác nhận → đã xác nhận → đang ở → đã trả phòng, kéo theo trạng thái phòng. */
    @Test
    @DisplayName("Vòng đời đơn: chờ xác nhận → đã xác nhận → đang ở → đã trả phòng, kéo theo trạng thái phòng")
    void bookingLifecycleChangesRoomStatus() {
        Room room = withId(new Room("201", 2, deluxe), 201L);
        Booking b = booking(TODAY, TODAY.plusDays(2), 2, room);
        assertThat(b.getStatus()).isEqualTo(BookingStatus.PENDING);

        assertThatThrownBy(() -> b.checkIn(TODAY)).hasMessageContaining("nhận phòng");
        b.confirm();
        assertThatThrownBy(() -> b.checkIn(TODAY.minusDays(1))).hasMessageContaining("Chưa đến ngày");

        b.checkIn(TODAY);
        assertThat(b.getStatus()).isEqualTo(BookingStatus.CHECKED_IN);
        assertThat(room.getStatus()).isEqualTo(RoomStatus.OCCUPIED);
        assertThatThrownBy(room::markReady).isInstanceOf(BusinessException.class);

        b.checkOut();
        assertThat(b.getStatus()).isEqualTo(BookingStatus.CHECKED_OUT);
        assertThat(room.getStatus()).isEqualTo(RoomStatus.CLEANING);
        room.markReady();
        assertThat(room.getStatus()).isEqualTo(RoomStatus.AVAILABLE);
    }

    /** Kiểm thử: Không nhận khách vào phòng đang dọn / bảo trì. */
    @Test
    @DisplayName("Không nhận khách vào phòng đang dọn / bảo trì")
    void cannotOccupyRoomThatIsNotReady() {
        Room room = withId(new Room("103", 1, standard), 103L);
        room.release();
        Booking b = booking(TODAY, TODAY.plusDays(1), 1, room);
        b.confirm();
        assertThatThrownBy(() -> b.checkIn(TODAY)).hasMessageContaining("chưa thể nhận khách");
    }

    /** Kiểm thử: Khách chỉ hủy được đơn trước ngày nhận phòng. */
    @Test
    @DisplayName("Khách chỉ hủy được đơn trước ngày nhận phòng")
    void cancellationRules() {
        Room room = withId(new Room("101", 1, standard), 101L);
        Booking b = booking(TODAY.plusDays(2), TODAY.plusDays(3), 1, room);
        assertThat(b.isCancellableByCustomer(TODAY)).isTrue();
        assertThat(b.isCancellableByCustomer(TODAY.plusDays(2))).isFalse();
        b.cancel();
        assertThat(b.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(b.overlaps(TODAY, TODAY.plusDays(10))).isFalse();
        assertThatThrownBy(b::cancel).isInstanceOf(BusinessException.class);
    }

    /** Kiểm thử: Strategy + Factory Method: chính sách giảm giá theo loại khuyến mãi. */
    @Test
    @DisplayName("Strategy + Factory Method: chính sách giảm giá theo loại khuyến mãi")
    void discountStrategies() {
        Promotion percent = new Promotion("giam10", "Giảm 10%", DiscountType.PERCENT, vnd(10), TODAY.minusDays(1), TODAY.plusDays(1));
        Promotion fixed = new Promotion("GIAM200K", "Giảm 200k", DiscountType.FIXED_AMOUNT, vnd(200_000), TODAY, TODAY);

        assertThat(percent.getCode()).isEqualTo("GIAM10");
        assertThat(percent.toPolicy()).isInstanceOf(PercentDiscount.class);
        assertThat(fixed.toPolicy()).isInstanceOf(FixedAmountDiscount.class);
        assertThat(percent.toPolicy().calculateDiscount(vnd(1_250_000))).isEqualByComparingTo(vnd(125_000));
        assertThat(fixed.toPolicy().calculateDiscount(vnd(1_000_000))).isEqualByComparingTo(vnd(200_000));
        assertThat(fixed.toPolicy().calculateDiscount(vnd(150_000))).isEqualByComparingTo(vnd(150_000));
        assertThat(new NoDiscount().calculateDiscount(vnd(999))).isEqualByComparingTo(BigDecimal.ZERO);

        assertThat(fixed.isValidOn(TODAY)).isTrue();
        assertThat(fixed.isValidOn(TODAY.plusDays(1))).isFalse();
        fixed.toggleActive();
        assertThat(fixed.isValidOn(TODAY)).isFalse();
    }

    /** Kiểm thử: Hóa đơn: tiền phòng + dịch vụ − khuyến mãi, thanh toán nhiều lần. */
    @Test
    @DisplayName("Hóa đơn: tiền phòng + dịch vụ − khuyến mãi, thanh toán nhiều lần")
    void invoiceWithServicesDiscountAndPartialPayments() {
        Room room = withId(new Room("201", 2, deluxe), 201L);
        Booking b = booking(TODAY, TODAY.plusDays(2), 2, room);
        b.setPromotion(new Promotion("GIAM10", "", DiscountType.PERCENT, vnd(10), TODAY, TODAY.plusDays(5)));
        b.confirm();
        ExtraService breakfast = new ExtraService("Ăn sáng", "suất", vnd(150_000));
        assertThatThrownBy(() -> b.addService(breakfast, 1)).hasMessageContaining("đang ở");
        b.checkIn(TODAY);
        b.addService(breakfast, 2);
        b.checkOut();

        Invoice invoice = new Invoice(b, null);
        invoice.calculate(b.getDiscountPolicy());
        // 2 đêm × 1.200.000 + 2 × 150.000 = 2.700.000; giảm 10% = 270.000
        assertThat(invoice.getRoomTotal()).isEqualByComparingTo(vnd(2_400_000));
        assertThat(invoice.getServiceTotal()).isEqualByComparingTo(vnd(300_000));
        assertThat(invoice.getDiscountAmount()).isEqualByComparingTo(vnd(270_000));
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo(vnd(2_430_000));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.UNPAID);
        assertThatThrownBy(() -> new Invoice(b, null)).hasMessageContaining("đã có hóa đơn");

        invoice.addPayment(new CashPayment(vnd(1_000_000), vnd(1_000_000)));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PARTIALLY_PAID);
        assertThatThrownBy(() -> invoice.addPayment(new TransferPayment(vnd(5_000_000), "FT1")))
                .hasMessageContaining("vượt quá");
        invoice.addPayment(new TransferPayment(vnd(1_430_000), "FT2611150001"));
        assertThat(invoice.isFullyPaid()).isTrue();
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
        assertThatThrownBy(() -> invoice.addPayment(new CashPayment(vnd(1), vnd(1)))).hasMessageContaining("đủ");
    }

    /** Kiểm thử: Đa hình Payment: mỗi hình thức tự kiểm tra dữ liệu riêng. */
    @Test
    @DisplayName("Đa hình Payment: mỗi hình thức tự kiểm tra dữ liệu riêng")
    void paymentPolymorphism() {
        Payment cash = PaymentFactory.create(PaymentMethod.CASH, vnd(450_000), vnd(500_000), null, null, null);
        Payment card = PaymentFactory.create(PaymentMethod.CARD, vnd(450_000), null, "1234", "AP123456", null);
        Payment transfer = PaymentFactory.create(PaymentMethod.TRANSFER, vnd(450_000), null, null, null, "FT001");

        assertThat(cash).isInstanceOf(CashPayment.class);
        assertThat(((CashPayment) cash).getChange()).isEqualByComparingTo(vnd(50_000));
        assertThat(card.getMethod()).isEqualTo(PaymentMethod.CARD);
        assertThat(card.getDetail()).contains("****1234");
        assertThat(transfer.getDetail()).contains("FT001");

        assertThatThrownBy(() -> new CashPayment(vnd(500_000), vnd(400_000)).process()).hasMessageContaining("nhỏ hơn");
        assertThatThrownBy(() -> new CardPayment(vnd(500_000), "12", "AP1").process()).hasMessageContaining("4 chữ số");
        assertThatThrownBy(() -> new CardPayment(vnd(500_000), "1234", " ").process()).hasMessageContaining("chuẩn chi");
        assertThatThrownBy(() -> new TransferPayment(vnd(500_000), null).process()).hasMessageContaining("mã giao dịch");
    }

    /** Kiểm thử: Chỉ đánh giá được đơn đã trả phòng, điểm 1–5, mỗi đơn một lần. */
    @Test
    @DisplayName("Chỉ đánh giá được đơn đã trả phòng, điểm 1–5, mỗi đơn một lần")
    void reviewRules() {
        Room room = withId(new Room("101", 1, standard), 101L);
        Booking b = booking(TODAY, TODAY.plusDays(1), 1, room);
        assertThatThrownBy(() -> new Review(b, 5, "Tốt")).isInstanceOf(BusinessException.class);
        b.confirm();
        b.checkIn(TODAY);
        b.checkOut();
        assertThatThrownBy(() -> new Review(b, 6, "")).hasMessageContaining("1 đến 5");
        Review review = new Review(b, 4, "  Sạch sẽ  ");
        assertThat(review.getComment()).isEqualTo("Sạch sẽ");
        assertThat(b.canBeReviewed()).isFalse();
        review.hide();
        assertThat(review.isHidden()).isTrue();
    }

    /** Kiểm thử: Kế thừa User: mỗi lớp con trả về vai trò của mình. */
    @Test
    @DisplayName("Kế thừa User: mỗi lớp con trả về vai trò của mình")
    void rolesArePolymorphic() {
        User manager = new Manager("Phạm Minh Quân", "0901", "q@x.vn", "NV001", TODAY);
        User receptionist = new Receptionist("Lê Thu Hà", "0902", "h@x.vn", "NV002", TODAY);
        assertThat(customer.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(manager.getRole()).isEqualTo(Role.MANAGER);
        assertThat(receptionist.getRole()).isEqualTo(Role.RECEPTIONIST);
        assertThat(manager.getRole().authority()).isEqualTo("ROLE_MANAGER");
        assertThat(customer.hasAccount()).isFalse();
        customer.lock();
        assertThat(customer.isActive()).isFalse();
    }
}
