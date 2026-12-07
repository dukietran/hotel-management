package com.hotel.dto;

import com.hotel.model.Promotion;
import com.hotel.model.Room;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Kết quả tính tiền tạm tính hiển thị cho khách trước khi xác nhận đặt phòng. */
public class BookingEstimate {

    /** Một dòng phòng trong bảng tạm tính. */
    public static class Line {
        /** Phòng. */
        private final Room room;
        /** Giá một đêm hiện hành. */
        private final BigDecimal pricePerNight;
        /** Thành tiền = giá một đêm × số đêm. */
        private final BigDecimal subtotal;

        /**
         * Tạo một dòng tạm tính.
         *
         * @param room phòng
         * @param pricePerNight giá một đêm
         * @param subtotal thành tiền
         */
        public Line(Room room, BigDecimal pricePerNight, BigDecimal subtotal) {
            this.room = room;
            this.pricePerNight = pricePerNight;
            this.subtotal = subtotal;
        }

        /** Trả về phòng. */
        public Room getRoom() {
            return room;
        }

        /** Trả về giá một đêm hiện hành. */
        public BigDecimal getPricePerNight() {
            return pricePerNight;
        }

        /** Trả về thành tiền = giá một đêm × số đêm. */
        public BigDecimal getSubtotal() {
            return subtotal;
        }
    }

    /** Số đêm ở. */
    private long nights;
    /** Các dòng phòng trong bảng tạm tính. */
    private final List<Line> lines = new ArrayList<>();
    /** Tổng tiền phòng. */
    private BigDecimal roomTotal = BigDecimal.ZERO;
    /** Số tiền được giảm. */
    private BigDecimal discount = BigDecimal.ZERO;
    /** Tổng phải trả sau giảm giá. */
    private BigDecimal total = BigDecimal.ZERO;
    /** Tổng sức chứa của các phòng đã chọn. */
    private int totalCapacity;
    /** Khuyến mãi được áp dụng, NULL nếu không có. */
    private Promotion promotion;
    /** Thông báo về mã khuyến mãi (đã áp dụng hoặc không hợp lệ). */
    private String promotionMessage;
    /** Mã khuyến mãi khách nhập có hợp lệ không. */
    private boolean promotionValid;

    /** Trả về số đêm ở. */
    public long getNights() {
        return nights;
    }

    /** Gán số đêm ở. */
    public void setNights(long nights) {
        this.nights = nights;
    }

    /** Trả về các dòng phòng trong bảng tạm tính. */
    public List<Line> getLines() {
        return lines;
    }

    /** Trả về tổng tiền phòng. */
    public BigDecimal getRoomTotal() {
        return roomTotal;
    }

    /** Gán tổng tiền phòng. */
    public void setRoomTotal(BigDecimal roomTotal) {
        this.roomTotal = roomTotal;
    }

    /** Trả về số tiền được giảm. */
    public BigDecimal getDiscount() {
        return discount;
    }

    /** Gán số tiền được giảm. */
    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    /** Trả về tổng phải trả sau giảm giá. */
    public BigDecimal getTotal() {
        return total;
    }

    /** Gán tổng phải trả sau giảm giá. */
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    /** Trả về tổng sức chứa của các phòng đã chọn. */
    public int getTotalCapacity() {
        return totalCapacity;
    }

    /** Gán tổng sức chứa của các phòng đã chọn. */
    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    /** Trả về khuyến mãi được áp dụng, NULL nếu không có. */
    public Promotion getPromotion() {
        return promotion;
    }

    /** Gán khuyến mãi được áp dụng, NULL nếu không có. */
    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    /** Trả về thông báo về mã khuyến mãi (đã áp dụng hoặc không hợp lệ). */
    public String getPromotionMessage() {
        return promotionMessage;
    }

    /** Gán thông báo về mã khuyến mãi (đã áp dụng hoặc không hợp lệ). */
    public void setPromotionMessage(String promotionMessage) {
        this.promotionMessage = promotionMessage;
    }

    /** Cho biết mã khuyến mãi khách nhập có hợp lệ không. */
    public boolean isPromotionValid() {
        return promotionValid;
    }

    /** Gán mã khuyến mãi khách nhập có hợp lệ không. */
    public void setPromotionValid(boolean promotionValid) {
        this.promotionValid = promotionValid;
    }
}
