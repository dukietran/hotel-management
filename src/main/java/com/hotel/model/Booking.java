package com.hotel.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Đơn đặt phòng của một khách hàng cho một khoảng ngày [checkInDate, checkOutDate).
 * Trạng thái chỉ thay đổi qua các phương thức có kiểm tra (tính đóng gói).
 */
@Entity
@Table(name = "bookings")
public class Booking {

    /** Khóa chính, cũng là mã đơn hiển thị cho khách. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Khách hàng đặt đơn (quan hệ n-1 với Customer). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /** Lễ tân tạo hộ; NULL nếu khách tự đặt trực tuyến. */
    @ManyToOne
    @JoinColumn(name = "created_by")
    private Employee createdBy;

    /** Mã khuyến mãi áp dụng cho đơn, NULL nếu không dùng. */
    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    /** Ngày nhận phòng. */
    @Column(nullable = false)
    private LocalDate checkInDate;

    /** Ngày trả phòng (không tính đêm của ngày này). */
    @Column(nullable = false)
    private LocalDate checkOutDate;

    /** Số khách. */
    @Column(nullable = false)
    private int numGuests;

    /** Trạng thái đơn trong vòng đời PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT hoặc CANCELLED. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    /** Thời điểm tạo đơn. */
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Các phòng trong đơn, mỗi phòng kèm giá đã chốt (quan hệ 1-n với BookingRoom). */
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<BookingRoom> bookingRooms = new ArrayList<>();

    /** Các dịch vụ khách đã dùng trong thời gian ở. */
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("usedAt ASC")
    private List<ServiceUsage> serviceUsages = new ArrayList<>();

    /** Hóa đơn của đơn, chỉ có sau khi trả phòng. */
    @OneToOne(mappedBy = "booking")
    private Invoice invoice;

    /** Đánh giá của khách sau khi trả phòng. */
    @OneToOne(mappedBy = "booking")
    private Review review;

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Booking() {
    }

    /**
     * Tạo đơn đặt phòng mới ở trạng thái Chờ xác nhận, sau khi kiểm tra khách hàng, ngày ở và số khách.
     *
     * @param customer khách hàng đặt phòng
     * @param checkInDate ngày nhận phòng
     * @param checkOutDate ngày trả phòng, phải sau ngày nhận
     * @param numGuests số khách, lớn hơn 0
     * @throws BusinessException nếu dữ liệu không hợp lệ
     */
    public Booking(Customer customer, LocalDate checkInDate, LocalDate checkOutDate, int numGuests) {
        if (customer == null) {
            throw new BusinessException("Đơn đặt phòng phải có khách hàng.");
        }
        if (checkInDate == null || checkOutDate == null || !checkInDate.isBefore(checkOutDate)) {
            throw new BusinessException("Ngày trả phòng phải sau ngày nhận phòng.");
        }
        if (numGuests <= 0) {
            throw new BusinessException("Số khách phải lớn hơn 0.");
        }
        this.customer = customer;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numGuests = numGuests;
    }

    // ------------------------------------------------------------------ tính toán

    /**
     * Tính số đêm ở = ngày trả phòng − ngày nhận phòng.
     *
     * @return số đêm
     */
    public long getNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    /**
     * Thêm một phòng vào đơn và chốt giá mỗi đêm tại thời điểm đặt; không cho thêm trùng phòng.
     *
     * @param room phòng cần thêm
     * @param pricePerNight giá một đêm được chốt vào đơn
     * @throws BusinessException nếu phòng đã có trong đơn
     */
    public void addRoom(Room room, BigDecimal pricePerNight) {
        boolean duplicated = bookingRooms.stream().anyMatch(br -> br.getRoom().getId().equals(room.getId()));
        if (duplicated) {
            throw new BusinessException("Phòng " + room.getRoomNumber() + " đã có trong đơn.");
        }
        bookingRooms.add(new BookingRoom(this, room, pricePerNight));
    }

    /** Ghi nhận dịch vụ khách sử dụng; chỉ khi khách đang ở. */
    public ServiceUsage addService(ExtraService service, int quantity) {
        if (status != BookingStatus.CHECKED_IN) {
            throw new BusinessException("Chỉ ghi nhận dịch vụ khi khách đang ở (đã nhận phòng).");
        }
        if (!service.isActive()) {
            throw new BusinessException("Dịch vụ \"" + service.getName() + "\" đã ngừng cung cấp.");
        }
        ServiceUsage usage = new ServiceUsage(this, service, quantity);
        serviceUsages.add(usage);
        return usage;
    }

    /**
     * Xóa một lần sử dụng dịch vụ ghi nhầm; chỉ làm được khi khách đang ở.
     *
     * @param usageId mã dòng dịch vụ cần xóa
     * @throws BusinessException nếu đơn không ở trạng thái Đang ở hoặc không tìm thấy dòng dịch vụ
     */
    public void removeService(Long usageId) {
        if (status != BookingStatus.CHECKED_IN) {
            throw new BusinessException("Chỉ xóa dịch vụ khi khách đang ở.");
        }
        boolean removed = serviceUsages.removeIf(u -> u.getId() != null && u.getId().equals(usageId));
        if (!removed) {
            throw new BusinessException("Không tìm thấy dịch vụ cần xóa.");
        }
    }

    /**
     * Tính tiền phòng = tổng (giá mỗi đêm × số đêm) của các phòng trong đơn.
     *
     * @return tiền phòng
     */
    public BigDecimal calculateRoomTotal() {
        long nights = getNights();
        return bookingRooms.stream()
                .map(br -> br.subtotal(nights))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Tính tổng tiền các dịch vụ khách đã dùng.
     *
     * @return tiền dịch vụ
     */
    public BigDecimal calculateServiceTotal() {
        return serviceUsages.stream()
                .map(ServiceUsage::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Chính sách giảm giá áp dụng cho đơn: theo mã khuyến mãi, hoặc không giảm. */
    public DiscountPolicy getDiscountPolicy() {
        return promotion != null ? promotion.toPolicy() : new NoDiscount();
    }

    /**
     * Tính số tiền được giảm trên (tiền phòng + tiền dịch vụ) theo chính sách giảm giá của mã khuyến mãi (mẫu
     * Strategy).
     *
     * @return số tiền giảm
     */
    public BigDecimal calculateDiscount() {
        return getDiscountPolicy().calculateDiscount(calculateRoomTotal().add(calculateServiceTotal()));
    }

    /** Tổng tiền tạm tính hiện tại (tiền phòng + dịch vụ − khuyến mãi). */
    public BigDecimal calculateEstimatedTotal() {
        return calculateRoomTotal().add(calculateServiceTotal()).subtract(calculateDiscount());
    }

    /** Hai khoảng [nhận, trả) giao nhau khi ngày nhận của đơn này trước ngày trả kia và ngược lại. */
    public boolean overlaps(LocalDate from, LocalDate to) {
        return status.isActive() && checkInDate.isBefore(to) && checkOutDate.isAfter(from);
    }

    /**
     * Tính tổng sức chứa của các phòng trong đơn, dùng để kiểm tra đủ chỗ cho số khách.
     *
     * @return tổng số khách tối đa
     */
    public int getTotalCapacity() {
        return bookingRooms.stream().mapToInt(br -> br.getRoom().getRoomType().getCapacity()).sum();
    }

    /**
     * Ghép các số phòng trong đơn thành chuỗi để hiển thị, ví dụ "101, 102".
     *
     * @return chuỗi số phòng
     */
    public String getRoomNumbers() {
        return bookingRooms.stream().map(br -> br.getRoom().getRoomNumber()).collect(Collectors.joining(", "));
    }

    /**
     * Cho biết đơn do lễ tân tạo tại quầy (có người tạo) hay khách tự đặt trực tuyến.
     *
     * @return true nếu là đơn tại quầy
     */
    public boolean isWalkIn() {
        return createdBy != null;
    }

    // ------------------------------------------------------------------ vòng đời

    /**
     * Lễ tân xác nhận đơn: Chờ xác nhận → Đã xác nhận.
     *
     * @throws BusinessException nếu đơn không ở trạng thái Chờ xác nhận
     */
    public void confirm() {
        requireStatus(BookingStatus.PENDING, "xác nhận");
        status = BookingStatus.CONFIRMED;
    }

    /**
     * Hủy đơn; chỉ hủy được đơn Chờ xác nhận hoặc Đã xác nhận.
     *
     * @throws BusinessException nếu đơn đã nhận phòng, đã trả phòng hoặc đã hủy
     */
    public void cancel() {
        if (status != BookingStatus.PENDING && status != BookingStatus.CONFIRMED) {
            throw new BusinessException("Chỉ hủy được đơn đang chờ xác nhận hoặc đã xác nhận (đơn hiện ở trạng thái \""
                    + status.getLabel() + "\").");
        }
        status = BookingStatus.CANCELLED;
    }

    /**
     * Nhận phòng: đơn phải Đã xác nhận và hôm nay nằm trong khoảng ngày ở; các phòng chuyển sang Có khách.
     *
     * @param today ngày thực hiện nhận phòng
     * @throws BusinessException nếu sai trạng thái, chưa đến ngày nhận hoặc đã quá ngày trả
     */
    public void checkIn(LocalDate today) {
        requireStatus(BookingStatus.CONFIRMED, "nhận phòng");
        if (today.isBefore(checkInDate)) {
            throw new BusinessException("Chưa đến ngày nhận phòng của đơn này.");
        }
        if (!today.isBefore(checkOutDate)) {
            throw new BusinessException("Đã quá ngày trả phòng của đơn này, không thể nhận phòng.");
        }
        bookingRooms.forEach(br -> br.getRoom().occupy());
        status = BookingStatus.CHECKED_IN;
    }

    /**
     * Trả phòng: đơn phải Đang ở; các phòng chuyển sang Đang dọn và đơn chuyển sang Đã trả phòng.
     *
     * @throws BusinessException nếu đơn không ở trạng thái Đang ở
     */
    public void checkOut() {
        requireStatus(BookingStatus.CHECKED_IN, "trả phòng");
        bookingRooms.forEach(br -> br.getRoom().release());
        status = BookingStatus.CHECKED_OUT;
    }

    /**
     * Cho biết khách có tự hủy được đơn không: đơn còn hiệu lực và chưa đến ngày nhận phòng.
     *
     * @param today ngày hiện tại
     * @return true nếu khách được tự hủy
     */
    public boolean isCancellableByCustomer(LocalDate today) {
        return (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) && today.isBefore(checkInDate);
    }

    /**
     * Cho biết đơn có được đánh giá không: đã trả phòng và chưa có đánh giá.
     *
     * @return true nếu được đánh giá
     */
    public boolean canBeReviewed() {
        return status == BookingStatus.CHECKED_OUT && review == null;
    }

    /**
     * Kiểm tra đơn đang ở đúng trạng thái trước khi chuyển sang trạng thái mới.
     *
     * @param expected trạng thái bắt buộc
     * @param action tên thao tác dùng trong thông báo lỗi
     * @throws BusinessException nếu trạng thái hiện tại khác trạng thái bắt buộc
     */
    private void requireStatus(BookingStatus expected, String action) {
        if (status != expected) {
            throw new BusinessException("Không thể " + action + ": đơn đang ở trạng thái \"" + status.getLabel()
                    + "\" (cần \"" + expected.getLabel() + "\").");
        }
    }

    // ------------------------------------------------------------------ getter / setter

    /** Trả về khóa chính, cũng là mã đơn hiển thị cho khách. */
    public Long getId() {
        return id;
    }

    /** Trả về khách hàng đặt đơn (quan hệ n-1 với Customer). */
    public Customer getCustomer() {
        return customer;
    }

    /** Trả về lễ tân tạo hộ; NULL nếu khách tự đặt trực tuyến. */
    public Employee getCreatedBy() {
        return createdBy;
    }

    /** Gán lễ tân tạo hộ; NULL nếu khách tự đặt trực tuyến. */
    public void setCreatedBy(Employee createdBy) {
        this.createdBy = createdBy;
    }

    /** Trả về mã khuyến mãi áp dụng cho đơn, NULL nếu không dùng. */
    public Promotion getPromotion() {
        return promotion;
    }

    /** Gán mã khuyến mãi áp dụng cho đơn, NULL nếu không dùng. */
    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    /** Trả về ngày nhận phòng. */
    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    /** Trả về ngày trả phòng (không tính đêm của ngày này). */
    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    /** Trả về số khách. */
    public int getNumGuests() {
        return numGuests;
    }

    /** Trả về trạng thái đơn trong vòng đời PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT hoặc CANCELLED. */
    public BookingStatus getStatus() {
        return status;
    }

    /** Trả về thời điểm tạo đơn. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Dùng khi nạp dữ liệu mẫu (đơn tạo trong quá khứ). */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** Trả về các phòng trong đơn, mỗi phòng kèm giá đã chốt (quan hệ 1-n với BookingRoom). */
    public List<BookingRoom> getBookingRooms() {
        return bookingRooms;
    }

    /** Trả về các dịch vụ khách đã dùng trong thời gian ở. */
    public List<ServiceUsage> getServiceUsages() {
        return serviceUsages;
    }

    /** Trả về hóa đơn của đơn, chỉ có sau khi trả phòng. */
    public Invoice getInvoice() {
        return invoice;
    }

    /**
     * Gắn hóa đơn vào đơn; chỉ lớp Invoice trong cùng gói gọi khi lập hóa đơn.
     *
     * @param invoice hóa đơn vừa lập
     */
    void attachInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    /** Trả về đánh giá của khách sau khi trả phòng. */
    public Review getReview() {
        return review;
    }

    /**
     * Gắn đánh giá vào đơn; chỉ lớp Review trong cùng gói gọi khi khách gửi đánh giá.
     *
     * @param review đánh giá vừa tạo
     */
    void attachReview(Review review) {
        this.review = review;
    }
}
