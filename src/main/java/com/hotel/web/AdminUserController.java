package com.hotel.web;

import com.hotel.dto.EmployeeForm;
import com.hotel.model.BusinessException;
import com.hotel.model.Employee;
import com.hotel.model.Role;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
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

/** Quản lý tài khoản nhân viên, phân quyền và khóa / mở khóa tài khoản. */
@Controller
@RequestMapping("/admin")
public class AdminUserController {

    /** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản. */
    private final AccountService accountService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param accountService nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản
     */
    public AdminUserController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * GET /admin/employees: danh sách nhân viên và form tạo tài khoản (ngày vào làm mặc định hôm nay).
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/employees
     */
    @GetMapping("/employees")
    public String employees(Model model) {
        EmployeeForm form = new EmployeeForm();
        form.setHireDate(LocalDate.now());
        return employeesPage(form, model);
    }

    /**
     * POST /admin/employees: tạo tài khoản lễ tân hoặc quản lý. Nếu dữ liệu sai, hiển thị lại form kèm lỗi.
     *
     * @param form dữ liệu form nhân viên
     * @param model dữ liệu gửi sang giao diện
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return trang danh sách hoặc form kèm lỗi
     */
    @PostMapping("/employees")
    public String createEmployee(@ModelAttribute("form") EmployeeForm form, Model model, RedirectAttributes ra) {
        try {
            Employee employee = accountService.createEmployee(form);
            ra.addFlashAttribute("success", "Đã tạo tài khoản " + employee.getRole().getLabel().toLowerCase()
                    + " \"" + employee.getUsername() + "\".");
            return "redirect:/admin/employees";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return employeesPage(form, model);
        }
    }

    /**
     * POST /admin/employees/{id}/password: đặt lại mật khẩu cho nhân viên.
     *
     * @param id mã nhân viên
     * @param newPassword mật khẩu mới
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách nhân viên
     */
    @PostMapping("/employees/{id}/password")
    public String resetPassword(@PathVariable Long id, @RequestParam String newPassword, RedirectAttributes ra) {
        accountService.resetPassword(id, newPassword);
        ra.addFlashAttribute("success", "Đã đặt lại mật khẩu cho nhân viên.");
        return "redirect:/admin/employees";
    }

    /** Khóa / mở khóa tài khoản nhân viên hoặc khách hàng, rồi quay lại trang trước. */
    @PostMapping("/users/{id}/lock")
    public String lock(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal me,
                       HttpServletRequest request, RedirectAttributes ra) {
        accountService.setLocked(id, true, me.getId());
        ra.addFlashAttribute("success", "Đã khóa tài khoản.");
        return back(request);
    }

    /**
     * POST /admin/users/{id}/unlock: mở khóa tài khoản rồi quay lại trang trước.
     *
     * @param id mã người dùng
     * @param me người đang đăng nhập (quản lý)
     * @param request yêu cầu HTTP, dùng để lấy trang trước
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về trang trước
     */
    @PostMapping("/users/{id}/unlock")
    public String unlock(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal me,
                         HttpServletRequest request, RedirectAttributes ra) {
        accountService.setLocked(id, false, me.getId());
        ra.addFlashAttribute("success", "Đã mở khóa tài khoản.");
        return back(request);
    }

    /**
     * Quay lại trang trước (theo header Referer), không có thì về danh sách nhân viên.
     *
     * @param request yêu cầu HTTP
     * @return chuỗi chuyển hướng
     */
    private String back(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer == null || referer.isBlank() ? "/admin/employees" : referer);
    }

    /**
     * Chuẩn bị dữ liệu chung của trang nhân viên: form, danh sách, các vai trò được tạo.
     *
     * @param form form đang hiển thị
     * @param model dữ liệu gửi sang giao diện
     * @return tên trang admin/employees
     */
    private String employeesPage(EmployeeForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("employees", accountService.listEmployees());
        model.addAttribute("roles", new Role[]{Role.RECEPTIONIST, Role.MANAGER});
        return "admin/employees";
    }
}
