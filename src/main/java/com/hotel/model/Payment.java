package com.hotel.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Lớp trừu tượng: một lần thanh toán cho hóa đơn, do một nhân viên thu.
 * Cây kế thừa lưu chung bảng payments, phân biệt bằng cột method (SINGLE_TABLE).
 */
@Entity
@Table(name = "payments")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "method", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Payment {

    /** Khóa chính, CSDL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Hóa đơn được thanh toán. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    /** Nhân viên thu tiền. */
    @ManyToOne
    @JoinColumn(name = "received_by")
    private Employee receivedBy;

    /** Số tiền của lần thanh toán. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /** Thời điểm thanh toán; báo cáo doanh thu tính theo ngày này. */
    @Column(nullable = false)
    private LocalDateTime paidAt = LocalDateTime.now();

    /** Constructor không tham số, chỉ dành cho JPA (Hibernate) dùng khi đọc dữ liệu từ CSDL. */
    protected Payment() {
    }

    /**
     * Khởi tạo lần thanh toán với số tiền; dùng cho các lớp con.
     *
     * @param amount số tiền thanh toán
     */
    protected Payment(BigDecimal amount) {
        this.amount = amount;
    }

    /** Mỗi phương thức thanh toán tự kiểm tra dữ liệu theo cách riêng (đa hình). */
    public abstract void process();

    /**
     * Phương thức thanh toán; mỗi lớp con trả về giá trị của mình (đa hình).
     *
     * @return phương thức thanh toán
     */
    public abstract PaymentMethod getMethod();

    /** Mô tả ngắn chi tiết thanh toán, dùng khi in hóa đơn. */
    public abstract String getDetail();

    /**
     * Gắn lần thanh toán vào hóa đơn; chỉ Invoice.addPayment() gọi.
     *
     * @param invoice hóa đơn được thanh toán
     */
    void attachTo(Invoice invoice) {
        this.invoice = invoice;
    }

    /** Gán nhân viên thu tiền. */
    public void setReceivedBy(Employee receivedBy) {
        this.receivedBy = receivedBy;
    }

    /** Dùng khi nạp dữ liệu mẫu. */
    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    /** Trả về khóa chính, CSDL tự tăng. */
    public Long getId() {
        return id;
    }

    /** Trả về hóa đơn được thanh toán. */
    public Invoice getInvoice() {
        return invoice;
    }

    /** Trả về nhân viên thu tiền. */
    public Employee getReceivedBy() {
        return receivedBy;
    }

    /** Trả về số tiền của lần thanh toán. */
    public BigDecimal getAmount() {
        return amount;
    }

    /** Trả về thời điểm thanh toán; báo cáo doanh thu tính theo ngày này. */
    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
