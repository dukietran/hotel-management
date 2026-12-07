package com.hotel.web;

import com.hotel.model.Booking;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.BookingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Khách hàng xem, hủy đơn của mình và đánh giá sau khi trả phòng. */
@Controller
@RequestMapping("/my/bookings")
public class MyBookingController {

    /** Nghiệp vụ đặt phòng. */
    private final BookingService bookingService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param bookingService nghiệp vụ đặt phòng
     */
    public MyBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * GET /my/bookings: danh sách đơn của khách đang đăng nhập.
     *
     * @param me khách hàng đang đăng nhập
     * @param model dữ liệu gửi sang giao diện
     * @return trang customer/my-bookings
     */
    @GetMapping
    public String list(@AuthenticationPrincipal AppUserPrincipal me, Model model) {
        model.addAttribute("bookings", bookingService.getBookingsOfCustomer(me.getId()));
        model.addAttribute("today", LocalDate.now());
        return "customer/my-bookings";
    }

    /**
     * GET /my/bookings/{id}: chi tiết một đơn của khách (không xem được đơn của người khác).
     *
     * @param id mã đơn
     * @param me khách hàng đang đăng nhập
     * @param model dữ liệu gửi sang giao diện
     * @return trang customer/my-booking-detail
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal me, Model model) {
        Booking booking = bookingService.getBookingOfCustomer(id, me.getId());
        model.addAttribute("booking", booking);
        model.addAttribute("today", LocalDate.now());
        return "customer/my-booking-detail";
    }

    /**
     * POST /my/bookings/{id}/cancel: khách tự hủy đơn trước ngày nhận phòng.
     *
     * @param id mã đơn
     * @param me khách hàng đang đăng nhập
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal me, RedirectAttributes ra) {
        bookingService.cancelBooking(id, me.getId());
        ra.addFlashAttribute("success", "Đã hủy đơn #" + id + ".");
        return "redirect:/my/bookings/" + id;
    }

    /**
     * POST /my/bookings/{id}/review: khách gửi đánh giá sau khi trả phòng.
     *
     * @param id mã đơn
     * @param rating số sao từ 1 đến 5
     * @param comment nhận xét, có thể để trống
     * @param me khách hàng đang đăng nhập
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/review")
    public String review(@PathVariable Long id, @RequestParam int rating,
                         @RequestParam(required = false) String comment,
                         @AuthenticationPrincipal AppUserPrincipal me, RedirectAttributes ra) {
        bookingService.addReview(id, me.getId(), rating, comment);
        ra.addFlashAttribute("success", "Cảm ơn bạn đã đánh giá!");
        return "redirect:/my/bookings/" + id;
    }
}
