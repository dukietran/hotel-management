package com.hotel.web;

import com.hotel.dto.BookingEstimate;
import com.hotel.dto.BookingForm;
import com.hotel.model.Booking;
import com.hotel.model.BusinessException;
import com.hotel.model.Room;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.BookingService;
import com.hotel.service.CatalogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Tìm phòng trống và đặt phòng trực tuyến.
 * Chỉ phụ thuộc vào interface BookingService (Spring tiêm BookingServiceImpl qua constructor).
 */
@Controller
public class BookingController {

    /** Nghiệp vụ đặt phòng. */
    private final BookingService bookingService;
    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param bookingService nghiệp vụ đặt phòng
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     */
    public BookingController(BookingService bookingService, CatalogService catalogService) {
        this.bookingService = bookingService;
        this.catalogService = catalogService;
    }

    /**
     * GET /rooms/search: tìm phòng trống theo ngày, số khách, loại phòng, khoảng giá. Không chọn ngày thì mặc định
     * hôm nay → ngày mai; ngày sai thì hiện thông báo thay vì báo lỗi.
     *
     * @param checkIn ngày nhận phòng
     * @param checkOut ngày trả phòng
     * @param guests số khách, mặc định 2
     * @param roomTypeId lọc loại phòng
     * @param minPrice giá thấp nhất
     * @param maxPrice giá cao nhất
     * @param model dữ liệu gửi sang giao diện
     * @return trang public/search
     */
    @GetMapping("/rooms/search")
    public String searchRooms(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                              @RequestParam(defaultValue = "2") int guests,
                              @RequestParam(required = false) Long roomTypeId,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              Model model) {
        LocalDate in = checkIn != null ? checkIn : LocalDate.now();
        LocalDate out = checkOut != null ? checkOut : in.plusDays(1);
        model.addAttribute("checkIn", in);
        model.addAttribute("checkOut", out);
        model.addAttribute("guests", guests);
        model.addAttribute("roomTypeId", roomTypeId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("roomTypes", catalogService.listRoomTypes());
        try {
            List<Room> rooms = bookingService.findAvailableRooms(in, out, guests, roomTypeId, minPrice, maxPrice);
            model.addAttribute("rooms", rooms);
            model.addAttribute("nights", ChronoUnit.DAYS.between(in, out));
        } catch (BusinessException ex) {
            model.addAttribute("rooms", List.of());
            model.addAttribute("nights", 0);
            model.addAttribute("searchError", ex.getMessage());
        }
        return "public/search";
    }

    /** Trang xác nhận: hiển thị tổng tiền tạm tính, cho nhập mã khuyến mãi. */
    @GetMapping("/booking/new")
    public String confirmBooking(@ModelAttribute("form") BookingForm form, Model model) {
        BookingEstimate estimate = bookingService.estimateTotal(form);
        model.addAttribute("estimate", estimate);
        return "customer/booking-confirm";
    }

    /**
     * POST /booking: khách xác nhận đặt phòng; tạo đơn Chờ xác nhận rồi chuyển tới trang chi tiết đơn.
     *
     * @param form thông tin đặt phòng
     * @param principal khách đang đăng nhập
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng tới /my/bookings/{id}
     */
    @PostMapping("/booking")
    public String createBooking(@ModelAttribute("form") BookingForm form,
                                @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes ra) {
        Booking booking = bookingService.createBooking(principal.getId(), form);
        ra.addFlashAttribute("success", "Đặt phòng thành công! Đơn #" + booking.getId()
                + " đang chờ khách sạn xác nhận.");
        return "redirect:/my/bookings/" + booking.getId();
    }
}
