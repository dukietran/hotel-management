package com.hotel.web;

import com.hotel.dto.CheckInForm;
import com.hotel.dto.WalkInBookingForm;
import com.hotel.model.Booking;
import com.hotel.model.BookingStatus;
import com.hotel.model.BusinessException;
import com.hotel.model.Invoice;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.AccountService;
import com.hotel.service.BookingService;
import com.hotel.service.CatalogService;
import com.hotel.service.FrontDeskService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/** Lễ tân xử lý đơn: xác nhận, hủy, tạo đơn tại quầy, nhận phòng, ghi dịch vụ, trả phòng. */
@Controller
@RequestMapping("/staff/bookings")
public class StaffBookingController {

    /** Nghiệp vụ đặt phòng. */
    private final BookingService bookingService;
    /** Nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, thu tiền. */
    private final FrontDeskService frontDeskService;
    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;
    /** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản. */
    private final AccountService accountService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param bookingService nghiệp vụ đặt phòng
     * @param frontDeskService nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, thu tiền
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     * @param accountService nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản
     */
    public StaffBookingController(BookingService bookingService, FrontDeskService frontDeskService,
                                  CatalogService catalogService, AccountService accountService) {
        this.bookingService = bookingService;
        this.frontDeskService = frontDeskService;
        this.catalogService = catalogService;
        this.accountService = accountService;
    }

    /**
     * GET /staff/bookings: tìm đơn theo trạng thái và từ khóa (mã đơn, tên, số điện thoại, số phòng).
     *
     * @param status trạng thái cần lọc
     * @param q từ khóa
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/bookings
     */
    @GetMapping
    public String list(@RequestParam(required = false) BookingStatus status,
                       @RequestParam(required = false) String q, Model model) {
        model.addAttribute("bookings", bookingService.searchBookings(status, q));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("q", q);
        return "staff/bookings";
    }

    /**
     * GET /staff/bookings/{id}: chi tiết đơn cho lễ tân; đơn Đã xác nhận có thêm form nhận phòng (CCCD điền sẵn, danh
     * sách phòng có thể đổi).
     *
     * @param id mã đơn
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/booking-detail
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Booking booking = bookingService.getBooking(id);
        model.addAttribute("booking", booking);
        model.addAttribute("services", catalogService.listActiveServices());
        model.addAttribute("today", LocalDate.now());
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            CheckInForm checkInForm = new CheckInForm();
            checkInForm.setIdCardNo(booking.getCustomer().getIdCardNo());
            model.addAttribute("checkInForm", checkInForm);
            model.addAttribute("roomOptions", frontDeskService.findRoomsForCheckIn(booking));
        }
        return "staff/booking-detail";
    }

    /**
     * POST /staff/bookings/{id}/confirm: xác nhận đơn trực tuyến.
     *
     * @param id mã đơn
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.confirmBooking(id);
        ra.addFlashAttribute("success", "Đã xác nhận đơn #" + id + ".");
        return "redirect:/staff/bookings/" + id;
    }

    /**
     * POST /staff/bookings/{id}/cancel: lễ tân hủy đơn.
     *
     * @param id mã đơn
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.cancelByStaff(id);
        ra.addFlashAttribute("success", "Đã hủy đơn #" + id + ".");
        return "redirect:/staff/bookings/" + id;
    }

    /**
     * POST /staff/bookings/{id}/check-in: nhận phòng (đối chiếu CCCD, đổi phòng nếu cần).
     *
     * @param id mã đơn
     * @param form số CCCD và phòng chọn cho từng dòng phòng
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/check-in")
    public String checkIn(@PathVariable Long id, @ModelAttribute CheckInForm form, RedirectAttributes ra) {
        frontDeskService.checkIn(id, form);
        ra.addFlashAttribute("success", "Khách đã nhận phòng (check-in) cho đơn #" + id + ".");
        return "redirect:/staff/bookings/" + id;
    }

    /**
     * POST /staff/bookings/{id}/services: ghi dịch vụ khách dùng.
     *
     * @param id mã đơn
     * @param serviceId mã dịch vụ
     * @param quantity số lượng, mặc định 1
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/services")
    public String addService(@PathVariable Long id, @RequestParam(required = false) Long serviceId,
                             @RequestParam(defaultValue = "1") int quantity, RedirectAttributes ra) {
        frontDeskService.addService(id, serviceId, quantity);
        ra.addFlashAttribute("success", "Đã ghi nhận dịch vụ.");
        return "redirect:/staff/bookings/" + id;
    }

    /**
     * POST /staff/bookings/{id}/services/{usageId}/delete: xóa dòng dịch vụ ghi nhầm.
     *
     * @param id mã đơn
     * @param usageId mã dòng dịch vụ
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping("/{id}/services/{usageId}/delete")
    public String removeService(@PathVariable Long id, @PathVariable Long usageId, RedirectAttributes ra) {
        frontDeskService.removeService(id, usageId);
        ra.addFlashAttribute("success", "Đã xóa dịch vụ.");
        return "redirect:/staff/bookings/" + id;
    }

    /**
     * POST /staff/bookings/{id}/check-out: trả phòng, hệ thống tự lập hóa đơn rồi chuyển sang trang hóa đơn để thu
     * tiền.
     *
     * @param id mã đơn
     * @param me nhân viên lập hóa đơn
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng tới /staff/invoices/{id}
     */
    @PostMapping("/{id}/check-out")
    public String checkOut(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal me, RedirectAttributes ra) {
        Invoice invoice = frontDeskService.checkOut(id, me.getId());
        ra.addFlashAttribute("success", "Khách đã trả phòng. Hóa đơn #" + invoice.getId() + " đã được lập.");
        return "redirect:/staff/invoices/" + invoice.getId();
    }

    // ------------------------------------------------------------------ tạo đơn tại quầy

    /**
     * GET /staff/bookings/new: form đặt phòng tại quầy, hiện các phòng trống cho khoảng ngày (mặc định hôm nay → ngày
     * mai) và danh sách khách có sẵn.
     *
     * @param form dữ liệu form đặt tại quầy
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/booking-new
     */
    @GetMapping("/new")
    public String newBooking(@ModelAttribute("form") WalkInBookingForm form, Model model) {
        if (form.getCheckInDate() == null) {
            form.setCheckInDate(LocalDate.now());
        }
        if (form.getCheckOutDate() == null) {
            form.setCheckOutDate(form.getCheckInDate().plusDays(1));
        }
        try {
            model.addAttribute("rooms", bookingService.findAvailableRooms(form.getCheckInDate(),
                    form.getCheckOutDate(), 1, null, null, null));
        } catch (BusinessException ex) {
            model.addAttribute("rooms", List.of());
            model.addAttribute("searchError", ex.getMessage());
        }
        model.addAttribute("customers", accountService.searchCustomers(null));
        return "staff/booking-new";
    }

    /**
     * POST /staff/bookings: tạo đơn tại quầy, đơn được xác nhận ngay.
     *
     * @param form dữ liệu form đặt tại quầy
     * @param me lễ tân tạo đơn
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết đơn
     */
    @PostMapping
    public String createWalkIn(@ModelAttribute("form") WalkInBookingForm form,
                               @AuthenticationPrincipal AppUserPrincipal me, RedirectAttributes ra) {
        Booking booking = bookingService.createWalkInBooking(form, me.getId());
        ra.addFlashAttribute("success", "Đã tạo đơn #" + booking.getId() + " cho khách "
                + booking.getCustomer().getFullName() + " (đã xác nhận).");
        return "redirect:/staff/bookings/" + booking.getId();
    }
}
