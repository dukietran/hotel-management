package com.hotel.web;

import com.hotel.model.DiscountType;
import com.hotel.model.MoneyText;
import com.hotel.model.Promotion;
import com.hotel.model.Review;
import com.hotel.model.RoomType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Hàm định dạng dùng trong giao diện Thymeleaf, gọi bằng cú pháp {@code ${@fmt.money(x)}}. */
@Component("fmt")
public class ViewHelper {

    /** Định dạng ngày dd/MM/yyyy. */
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Định dạng ngày giờ dd/MM/yyyy HH:mm. */
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** Tên thứ trong tuần, từ thứ hai đến chủ nhật. */
    private static final String[] WEEKDAYS = {"Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy", "Chủ nhật"};

    /**
     * Định dạng số tiền, ví dụ 1.200.000 đ.
     *
     * @param amount số tiền (BigDecimal, Long...), NULL hiển thị 0 đ
     * @return chuỗi số tiền
     */
    public String money(Number amount) {
        if (amount == null) {
            return MoneyText.format(BigDecimal.ZERO);
        }
        return MoneyText.format(amount instanceof BigDecimal bd ? bd : new BigDecimal(amount.toString()));
    }

    /** Số tiền rút gọn cho nhãn biểu đồ, ví dụ 12,5tr. */
    public String shortMoney(Number amount) {
        if (amount == null) {
            return "0";
        }
        double value = amount.doubleValue();
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#.#", symbols);
        if (value >= 1_000_000) {
            return df.format(value / 1_000_000) + "tr";
        }
        if (value >= 1_000) {
            return df.format(value / 1_000) + "k";
        }
        return df.format(value);
    }

    /**
     * Định dạng ngày dd/MM/yyyy.
     *
     * @param date ngày
     * @return chuỗi ngày, rỗng nếu NULL
     */
    public String date(LocalDate date) {
        return date == null ? "" : date.format(DATE);
    }

    /**
     * Định dạng ngày giờ dd/MM/yyyy HH:mm.
     *
     * @param dateTime ngày giờ
     * @return chuỗi ngày giờ, rỗng nếu NULL
     */
    public String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME);
    }

    /**
     * Tên thứ trong tuần của một ngày, ví dụ Thứ hai.
     *
     * @param date ngày
     * @return tên thứ, rỗng nếu NULL
     */
    public String weekday(LocalDate date) {
        return date == null ? "" : WEEKDAYS[date.getDayOfWeek().getValue() - 1];
    }

    /**
     * Số đêm giữa hai ngày.
     *
     * @param from ngày nhận phòng
     * @param to ngày trả phòng
     * @return số đêm, 0 nếu thiếu ngày
     */
    public long nights(LocalDate from, LocalDate to) {
        return (from == null || to == null) ? 0 : ChronoUnit.DAYS.between(from, to);
    }

    /**
     * Ngày hôm nay, dùng trong giao diện.
     *
     * @return ngày hiện tại
     */
    public LocalDate today() {
        return LocalDate.now();
    }

    /**
     * Hiển thị số sao bằng ký tự, ví dụ ★★★★☆.
     *
     * @param rating số sao
     * @return chuỗi 5 ký tự sao
     */
    public String stars(int rating) {
        int r = Math.max(0, Math.min(5, rating));
        return "★".repeat(r) + "☆".repeat(5 - r);
    }

    /**
     * Điểm đánh giá trung bình, một chữ số thập phân, ví dụ 4,5/5.
     *
     * @param reviews các đánh giá
     * @return chuỗi điểm trung bình, hoặc "Chưa có"
     */
    public String averageRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return "Chưa có";
        }
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator(',');
        return new DecimalFormat("0.0", symbols).format(avg) + "/5";
    }

    /**
     * Mô tả mức giảm của khuyến mãi, ví dụ "Giảm 10%" hoặc "Giảm 200.000 đ".
     *
     * @param promotion khuyến mãi
     * @return chuỗi mức giảm, rỗng nếu NULL
     */
    public String discount(Promotion promotion) {
        if (promotion == null) {
            return "";
        }
        if (promotion.getDiscountType() == DiscountType.PERCENT) {
            return "Giảm " + promotion.getDiscountValue().stripTrailingZeros().toPlainString() + "%";
        }
        return "Giảm " + money(promotion.getDiscountValue());
    }

    /**
     * Đường dẫn ảnh của loại phòng; chưa có ảnh thì dùng ảnh mặc định.
     *
     * @param type loại phòng
     * @return đường dẫn ảnh
     */
    public String roomImage(RoomType type) {
        return (type == null || type.getImageUrl() == null) ? "/images/room-default.svg" : type.getImageUrl();
    }

    /** Đơn giá × số lượng (dùng trong template thay cho biểu thức T(...)). */
    public BigDecimal times(BigDecimal price, Number quantity) {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity.longValue()));
    }

    /** Chữ cái đầu của tên (từ cuối trong họ tên tiếng Việt), dùng cho avatar. */
    public String initial(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[parts.length - 1].substring(0, 1).toUpperCase();
    }

    /** Phần trăm a/b (làm tròn), 0 nếu b = 0. */
    public long percent(Number part, Number total) {
        if (part == null || total == null || total.doubleValue() == 0) {
            return 0;
        }
        return Math.round(part.doubleValue() * 100.0 / total.doubleValue());
    }

    /**
     * Hiển thị số không có phần thập phân thừa (dùng điền sẵn ô nhập số).
     *
     * @param value số cần hiển thị
     * @return chuỗi số, rỗng nếu NULL
     */
    public String plain(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }
}
