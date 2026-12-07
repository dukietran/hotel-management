package com.hotel.web;

import com.hotel.dto.PaymentForm;
import com.hotel.model.Invoice;
import com.hotel.model.PaymentMethod;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.FrontDeskService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Hóa đơn: xem, ghi nhận thanh toán (tiền mặt / thẻ / chuyển khoản), in hóa đơn. */
@Controller
@RequestMapping("/staff/invoices")
public class InvoiceController {

    /** Nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, thu tiền. */
    private final FrontDeskService frontDeskService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param frontDeskService nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, thu tiền
     */
    public InvoiceController(FrontDeskService frontDeskService) {
        this.frontDeskService = frontDeskService;
    }

    /**
     * GET /staff/invoices: danh sách hóa đơn.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/invoices
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("invoices", frontDeskService.listInvoices());
        return "staff/invoices";
    }

    /**
     * GET /staff/invoices/{id}: chi tiết hóa đơn và form thu tiền (mặc định số tiền còn lại).
     *
     * @param id mã hóa đơn
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/invoice
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Invoice invoice = frontDeskService.getInvoice(id);
        PaymentForm form = new PaymentForm();
        form.setAmount(invoice.getRemainingAmount());
        model.addAttribute("invoice", invoice);
        model.addAttribute("form", form);
        model.addAttribute("methods", PaymentMethod.values());
        return "staff/invoice";
    }

    /**
     * POST /staff/invoices/{id}/payments: ghi nhận một lần thanh toán.
     *
     * @param id mã hóa đơn
     * @param form phương thức và số tiền
     * @param me nhân viên thu tiền
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về chi tiết hóa đơn
     */
    @PostMapping("/{id}/payments")
    public String addPayment(@PathVariable Long id, @ModelAttribute PaymentForm form,
                             @AuthenticationPrincipal AppUserPrincipal me, RedirectAttributes ra) {
        frontDeskService.addPayment(id, form, me.getId());
        ra.addFlashAttribute("success", "Đã ghi nhận thanh toán " + form.getMethod().getLabel().toLowerCase() + ".");
        return "redirect:/staff/invoices/" + id;
    }

    /**
     * GET /staff/invoices/{id}/print: trang in hóa đơn.
     *
     * @param id mã hóa đơn
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/invoice-print
     */
    @GetMapping("/{id}/print")
    public String print(@PathVariable Long id, Model model) {
        model.addAttribute("invoice", frontDeskService.getInvoice(id));
        return "staff/invoice-print";
    }
}
