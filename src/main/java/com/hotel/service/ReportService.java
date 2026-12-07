package com.hotel.service;

import com.hotel.model.Booking;
import com.hotel.model.BookingRoom;
import com.hotel.model.BookingStatus;
import com.hotel.model.Payment;
import com.hotel.model.RoomStatus;
import com.hotel.model.RoomType;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.PaymentRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.RoomTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Thống kê doanh thu, công suất phòng và số liệu cho bảng điều khiển. */
@Service
@Transactional(readOnly = true)
public class ReportService {

    /** Định dạng nhãn ngày trên biểu đồ, ví dụ 07/12. */
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("dd/MM");
    /** Định dạng nhãn tháng trên biểu đồ, ví dụ 12/2026. */
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MM/yyyy");

    /** Truy cập bảng bookings (đơn đặt phòng). */
    private final BookingRepository bookingRepository;
    /** Truy cập bảng payments (thanh toán). */
    private final PaymentRepository paymentRepository;
    /** Truy cập bảng rooms (phòng). */
    private final RoomRepository roomRepository;
    /** Truy cập bảng room_types (loại phòng). */
    private final RoomTypeRepository roomTypeRepository;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param bookingRepository truy cập bảng bookings (đơn đặt phòng)
     * @param paymentRepository truy cập bảng payments (thanh toán)
     * @param roomRepository truy cập bảng rooms (phòng)
     * @param roomTypeRepository truy cập bảng room_types (loại phòng)
     */
    public ReportService(BookingRepository bookingRepository, PaymentRepository paymentRepository,
                         RoomRepository roomRepository, RoomTypeRepository roomTypeRepository) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
    }

    /** Một cột trên biểu đồ: nhãn, giá trị và chiều cao (% so với cột cao nhất). */
    public static class ChartPoint {
        /** Nhãn của cột (ngày hoặc tháng). */
        private final String label;
        /** Giá trị của cột (số tiền). */
        private final BigDecimal value;
        /** Chiều cao cột theo % so với cột cao nhất. */
        private int percent;

        /**
         * Tạo một cột biểu đồ.
         *
         * @param label nhãn cột
         * @param value giá trị
         */
        public ChartPoint(String label, BigDecimal value) {
            this.label = label;
            this.value = value;
        }

        /** Trả về nhãn của cột (ngày hoặc tháng). */
        public String getLabel() {
            return label;
        }

        /** Trả về giá trị của cột (số tiền). */
        public BigDecimal getValue() {
            return value;
        }

        /** Trả về chiều cao cột theo % so với cột cao nhất. */
        public int getPercent() {
            return percent;
        }
    }

    /** Thống kê theo loại phòng: số đêm đã bán và doanh thu tiền phòng. */
    public static class RoomTypeStat {
        /** Loại phòng được thống kê. */
        private final RoomType roomType;
        /** Số đêm phòng đã bán. */
        private long nights;
        /** Doanh thu tiền phòng. */
        private BigDecimal revenue = BigDecimal.ZERO;

        /**
         * Tạo dòng thống kê rỗng cho một loại phòng.
         *
         * @param roomType loại phòng
         */
        public RoomTypeStat(RoomType roomType) {
            this.roomType = roomType;
        }

        /** Trả về loại phòng được thống kê. */
        public RoomType getRoomType() {
            return roomType;
        }

        /** Trả về số đêm phòng đã bán. */
        public long getNights() {
            return nights;
        }

        /** Trả về doanh thu tiền phòng. */
        public BigDecimal getRevenue() {
            return revenue;
        }
    }

    // ------------------------------------------------------------------ bảng điều khiển

    /**
     * Các đơn đã xác nhận có ngày nhận phòng là hôm nay (khách sắp đến).
     *
     * @return danh sách đơn
     */
    public List<Booking> arrivalsToday() {
        return bookingRepository.findByCheckInDateAndStatusOrderByIdAsc(LocalDate.now(), BookingStatus.CONFIRMED);
    }

    /**
     * Các đơn đang ở có ngày trả phòng là hôm nay (khách sắp đi).
     *
     * @return danh sách đơn
     */
    public List<Booking> departuresToday() {
        return bookingRepository.findByCheckOutDateAndStatusOrderByIdAsc(LocalDate.now(), BookingStatus.CHECKED_IN);
    }

    /**
     * Các đơn đang ở (khách đang lưu trú).
     *
     * @return danh sách đơn
     */
    public List<Booking> inHouse() {
        return bookingRepository.findByStatusOrderByCheckInDateAsc(BookingStatus.CHECKED_IN);
    }

    /**
     * Các đơn trực tuyến đang chờ lễ tân xác nhận.
     *
     * @return danh sách đơn
     */
    public List<Booking> pendingBookings() {
        return bookingRepository.findByStatusOrderByCheckInDateAsc(BookingStatus.PENDING);
    }

    /**
     * Đếm số phòng theo từng tình trạng (Sẵn sàng, Có khách, Đang dọn, Bảo trì).
     *
     * @return bảng tình trạng → số phòng
     */
    public Map<RoomStatus, Long> roomStatusCounts() {
        Map<RoomStatus, Long> counts = new EnumMap<>(RoomStatus.class);
        for (RoomStatus status : RoomStatus.values()) {
            counts.put(status, roomRepository.countByStatus(status));
        }
        return counts;
    }

    /**
     * Tổng số phòng của khách sạn.
     *
     * @return số phòng
     */
    public long totalRooms() {
        return roomRepository.count();
    }

    /** Đơn còn hiệu lực đang giữ từng phòng trong đêm {@code date}: mã phòng → đơn. */
    public Map<Long, Booking> roomBookingsOn(LocalDate date) {
        Map<Long, Booking> result = new LinkedHashMap<>();
        for (Booking booking : bookingRepository.findActiveOn(date)) {
            for (BookingRoom br : booking.getBookingRooms()) {
                result.put(br.getRoom().getId(), booking);
            }
        }
        return result;
    }

    /** Công suất phòng đêm nay (%): số phòng có khách đang ở / tổng số phòng. */
    public int occupancyToday() {
        long total = roomRepository.count();
        if (total == 0) {
            return 0;
        }
        long occupied = inHouse().stream().mapToLong(b -> b.getBookingRooms().size()).sum();
        return (int) Math.round(occupied * 100.0 / total);
    }

    /**
     * Doanh thu (tiền đã thu) từ đầu tháng này đến nay.
     *
     * @return số tiền
     */
    public BigDecimal revenueThisMonth() {
        YearMonth month = YearMonth.now();
        return sumPayments(month.atDay(1), month.atEndOfMonth().plusDays(1));
    }

    /**
     * Doanh thu (tiền đã thu) trong ngày hôm nay.
     *
     * @return số tiền
     */
    public BigDecimal revenueToday() {
        LocalDate today = LocalDate.now();
        return sumPayments(today, today.plusDays(1));
    }

    // ------------------------------------------------------------------ biểu đồ

    /** Doanh thu (tiền đã thu) theo ngày trong {@code days} ngày gần nhất. */
    public List<ChartPoint> revenueByDay(int days) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(days - 1L);
        Map<LocalDate, BigDecimal> sums = new LinkedHashMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            sums.put(d, BigDecimal.ZERO);
        }
        for (Payment p : paymentRepository.findByPaidAtGreaterThanEqualAndPaidAtLessThan(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay())) {
            sums.merge(p.getPaidAt().toLocalDate(), p.getAmount(), BigDecimal::add);
        }
        List<ChartPoint> points = new ArrayList<>();
        sums.forEach((d, v) -> points.add(new ChartPoint(d.format(DAY_LABEL), v)));
        return scale(points);
    }

    /** Doanh thu theo tháng trong {@code months} tháng gần nhất. */
    public List<ChartPoint> revenueByMonth(int months) {
        YearMonth last = YearMonth.now();
        YearMonth first = last.minusMonths(months - 1L);
        Map<YearMonth, BigDecimal> sums = new LinkedHashMap<>();
        for (YearMonth m = first; !m.isAfter(last); m = m.plusMonths(1)) {
            sums.put(m, BigDecimal.ZERO);
        }
        for (Payment p : paymentRepository.findByPaidAtGreaterThanEqualAndPaidAtLessThan(
                first.atDay(1).atStartOfDay(), last.atEndOfMonth().plusDays(1).atStartOfDay())) {
            sums.merge(YearMonth.from(p.getPaidAt()), p.getAmount(), BigDecimal::add);
        }
        List<ChartPoint> points = new ArrayList<>();
        sums.forEach((m, v) -> points.add(new ChartPoint(m.format(MONTH_LABEL), v)));
        return scale(points);
    }

    /** Công suất phòng (%) theo ngày: số phòng có khách ở đêm đó / tổng số phòng. */
    public List<ChartPoint> occupancyByDay(int days) {
        long totalRooms = roomRepository.count();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(days - 1L);
        List<Booking> stays = bookingRepository.findStaysBetween(from, to.plusDays(1));
        List<ChartPoint> points = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            LocalDate night = d;
            long occupied = stays.stream()
                    .filter(b -> !b.getCheckInDate().isAfter(night) && b.getCheckOutDate().isAfter(night))
                    .mapToLong(b -> b.getBookingRooms().size())
                    .sum();
            int percent = totalRooms == 0 ? 0 : (int) Math.round(occupied * 100.0 / totalRooms);
            ChartPoint point = new ChartPoint(d.format(DAY_LABEL), BigDecimal.valueOf(percent));
            point.percent = percent;
            points.add(point);
        }
        return points;
    }

    /** Số đêm đã bán và doanh thu tiền phòng theo loại phòng trong {@code days} ngày gần nhất. */
    public List<RoomTypeStat> roomTypeStats(int days) {
        LocalDate to = LocalDate.now().plusDays(1);
        LocalDate from = to.minusDays(days);
        Map<Long, RoomTypeStat> stats = new LinkedHashMap<>();
        roomTypeRepository.findAllByOrderByBasePriceAsc().forEach(t -> stats.put(t.getId(), new RoomTypeStat(t)));
        for (Booking b : bookingRepository.findStaysBetween(from, to)) {
            LocalDate start = b.getCheckInDate().isBefore(from) ? from : b.getCheckInDate();
            LocalDate end = b.getCheckOutDate().isAfter(to) ? to : b.getCheckOutDate();
            long nights = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(start, end));
            for (BookingRoom br : b.getBookingRooms()) {
                RoomTypeStat stat = stats.get(br.getRoom().getRoomType().getId());
                if (stat != null) {
                    stat.nights += nights;
                    stat.revenue = stat.revenue.add(br.getPricePerNight().multiply(BigDecimal.valueOf(nights)));
                }
            }
        }
        return new ArrayList<>(stats.values());
    }

    /**
     * Cộng giá trị các cột của một biểu đồ.
     *
     * @param points các cột
     * @return tổng giá trị
     */
    public BigDecimal sumOf(List<ChartPoint> points) {
        return points.stream().map(ChartPoint::getValue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ------------------------------------------------------------------ tiện ích

    /**
     * Cộng số tiền các lần thanh toán trong khoảng ngày [from, to).
     *
     * @param fromInclusive ngày bắt đầu (tính cả)
     * @param toExclusive ngày kết thúc (không tính)
     * @return tổng tiền đã thu
     */
    private BigDecimal sumPayments(LocalDate fromInclusive, LocalDate toExclusive) {
        return paymentRepository.findByPaidAtGreaterThanEqualAndPaidAtLessThan(
                        fromInclusive.atStartOfDay(), toExclusive.atStartOfDay())
                .stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Tính chiều cao mỗi cột theo % so với cột cao nhất để vẽ biểu đồ bằng CSS.
     *
     * @param points các cột
     * @return chính danh sách đó, đã có percent
     */
    private List<ChartPoint> scale(List<ChartPoint> points) {
        BigDecimal max = points.stream().map(ChartPoint::getValue).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        for (ChartPoint p : points) {
            p.percent = max.signum() == 0 ? 0
                    : p.value.multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
        }
        return points;
    }
}
