package com.hotel.web;

import com.hotel.dto.ProfileForm;
import com.hotel.model.Customer;
import com.hotel.service.AccountService;
import com.hotel.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Lễ tân tra cứu và cập nhật thông tin khách hàng. */
@Controller
@RequestMapping("/staff/customers")
public class StaffCustomerController {

    /** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản. */
    private final AccountService accountService;
    /** Nghiệp vụ đặt phòng. */
    private final BookingService bookingService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param accountService nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản
     * @param bookingService nghiệp vụ đặt phòng
     */
    public StaffCustomerController(AccountService accountService, BookingService bookingService) {
        this.accountService = accountService;
        this.bookingService = bookingService;
    }

    /**
     * GET /staff/customers: tra cứu khách hàng theo họ tên, số điện thoại, CCCD, email.
     *
     * @param q từ khóa
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/customers
     */
    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("customers", accountService.searchCustomers(q));
        model.addAttribute("q", q);
        return "staff/customers";
    }

    /**
     * GET /staff/customers/{id}: hồ sơ khách và các đơn của khách.
     *
     * @param id mã khách hàng
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/customer-detail
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Customer customer = accountService.getCustomer(id);
        ProfileForm form = new ProfileForm();
        form.setFullName(customer.getFullName());
        form.setEmail(customer.getEmail());
        form.setPhone(customer.getPhone());
        form.setIdCardNo(customer.getIdCardNo());
        model.addAttribute("customer", customer);
        model.addAttribute("form", form);
        model.addAttribute("bookings", bookingService.getBookingsOfCustomer(id));
        return "staff/customer-detail";
    }

    /**
     * POST /staff/customers/{id}: lễ tân cập nhật hồ sơ khách.
     *
     * @param id mã khách hàng
     * @param form dữ liệu hồ sơ
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về hồ sơ khách
     */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") ProfileForm form, RedirectAttributes ra) {
        accountService.updateCustomer(id, form);
        ra.addFlashAttribute("success", "Đã cập nhật thông tin khách hàng.");
        return "redirect:/staff/customers/" + id;
    }
}
