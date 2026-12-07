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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Hóa đơn của một đơn đặt phòng, lập khi khách trả phòng; có thể thanh toán nhiều lần. */
@Entity
@Table(name = "invoices")
public class Invoice {

    /** Khóa chính, cũng là số hóa đơn. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Đơn đặt phòng của hóa đơn (mỗi đơn tối đa một hóa đơn). */
    @OneToOne(optional = false)
    @JoinColumn(name = "booking_id", unique = true)
    private Booking booking;

    /** Nhân viên lập hóa đơn. */
    @ManyToOne
    @JoinColumn(name = "issued_by")
    private Employee issuedBy;

    /** Tiền phòng. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal roomTotal = BigDecimal.ZERO;

    /** Tiền dịch vụ. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal serviceTotal = BigDecimal.ZERO;

    /** Số tiền được giảm theo mã khuyến mãi. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /** Tổng phải trả = tiền phòng + tiền dịch vụ − giảm giá. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** Trạng thái thanh toán: chưa thanh toán, một phần, đã đủ. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    /** Thời điểm lập hóa đơn. */
    @Column(nullable = false)
    private LocalDateTime issuedAt = LocalDateTime.now();

    /** Các lần thanh toán của hóa đơn (quan hệ 1-n với Payment). */
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("paidAt ASC")
    private List<Payment> payments = new ArrayList<>();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Invoice() {
    }

    /**
     * Lập hóa đơn cho một đơn đặt phòng và gắn hóa đơn vào đơn.
     *
     * @param booking đơn đặt phòng chưa có hóa đơn
     * @param issuedBy nhân viên lập hóa đơn
     * @throws BusinessException nếu đơn đã có hóa đơn
     */
    public Invoice(Booking booking, Employee issuedBy) {
        if (booking.getInvoice() != null) {
            throw new BusinessException("Đơn #" + booking.getId() + " đã có hóa đơn.");
        }
        this.booking = booking;
        this.issuedBy = issuedBy;
        booking.attachInvoice(this);
    }

    /** Tính tiền với chính sách giảm giá; hóa đơn không cần biết loại giảm giá cụ thể (đa hình). */
    public void calculate(DiscountPolicy policy) {
        this.roomTotal = booking.calculateRoomTotal();
        this.serviceTotal = booking.calculateServiceTotal();
        BigDecimal subtotal = roomTotal.add(serviceTotal);
        this.discountAmount = policy.calculateDiscount(subtotal);
        this.totalAmount = subtotal.subtract(discountAmount);
        updateStatus();
    }

    /** Thêm một lần thanh toán: lớp con của Payment tự kiểm tra dữ liệu riêng trong process(). */
    public void addPayment(Payment payment) {
        if (status == InvoiceStatus.PAID) {
            throw new BusinessException("Hóa đơn đã được thanh toán đủ.");
        }
        if (payment.getAmount() == null || payment.getAmount().signum() <= 0) {
            throw new BusinessException("Số tiền thanh toán phải lớn hơn 0.");
        }
        if (payment.getAmount().compareTo(getRemainingAmount()) > 0) {
            throw new BusinessException("Số tiền thanh toán vượt quá số tiền còn lại.");
        }
        payment.attachTo(this);
        payment.process();
        payments.add(payment);
        updateStatus();
    }

    /**
     * Tính tổng số tiền đã thu qua các lần thanh toán.
     *
     * @return số tiền đã thu
     */
    public BigDecimal getPaidAmount() {
        return payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Tính số tiền còn phải thu = tổng phải trả − đã thu.
     *
     * @return số tiền còn lại
     */
    public BigDecimal getRemainingAmount() {
        return totalAmount.subtract(getPaidAmount());
    }

    /**
     * Cho biết hóa đơn đã thu đủ tiền chưa.
     *
     * @return true nếu không còn tiền phải thu
     */
    public boolean isFullyPaid() {
        return getRemainingAmount().signum() <= 0;
    }

    /**
     * Cập nhật trạng thái thanh toán theo số tiền đã thu: đủ → PAID, có thu một phần → PARTIALLY_PAID, chưa thu →
     * UNPAID.
     */
    private void updateStatus() {
        if (isFullyPaid()) {
            status = InvoiceStatus.PAID;
        } else if (getPaidAmount().signum() > 0) {
            status = InvoiceStatus.PARTIALLY_PAID;
        } else {
            status = InvoiceStatus.UNPAID;
        }
    }

    /** Dùng khi nạp dữ liệu mẫu (hóa đơn trong quá khứ). */
    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    /** Trả về khóa chính, cũng là số hóa đơn. */
    public Long getId() {
        return id;
    }

    /** Trả về đơn đặt phòng của hóa đơn (mỗi đơn tối đa một hóa đơn). */
    public Booking getBooking() {
        return booking;
    }

    /** Trả về nhân viên lập hóa đơn. */
    public Employee getIssuedBy() {
        return issuedBy;
    }

    /** Trả về tiền phòng. */
    public BigDecimal getRoomTotal() {
        return roomTotal;
    }

    /** Trả về tiền dịch vụ. */
    public BigDecimal getServiceTotal() {
        return serviceTotal;
    }

    /** Trả về số tiền được giảm theo mã khuyến mãi. */
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    /** Trả về tổng phải trả = tiền phòng + tiền dịch vụ − giảm giá. */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /** Trả về trạng thái thanh toán: chưa thanh toán, một phần, đã đủ. */
    public InvoiceStatus getStatus() {
        return status;
    }

    /** Trả về thời điểm lập hóa đơn. */
    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /** Trả về các lần thanh toán của hóa đơn (quan hệ 1-n với Payment). */
    public List<Payment> getPayments() {
        return payments;
    }
}
