package com.hotel.web;

import com.hotel.dto.RegisterForm;
import com.hotel.model.BusinessException;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Đăng nhập (do Spring Security xử lý) và đăng ký tài khoản khách hàng. */
@Controller
public class AuthController {

    /** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản. */
    private final AccountService accountService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param accountService nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản
     */
    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * GET /login: trang đăng nhập; người đã đăng nhập thì chuyển về trang chủ của vai trò. Việc kiểm tra mật khẩu do
     * Spring Security xử lý.
     *
     * @param me người đang đăng nhập, NULL nếu chưa đăng nhập
     * @return trang public/login hoặc chuyển hướng
     */
    @GetMapping("/login")
    public String login(@AuthenticationPrincipal AppUserPrincipal me) {
        if (me != null) {
            return "redirect:" + me.getRole().getHomeUrl();
        }
        return "public/login";
    }

    /**
     * GET /register: form đăng ký tài khoản khách hàng.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang public/register
     */
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "public/register";
    }

    /**
     * POST /register: kiểm tra form (Bean Validation) rồi tạo tài khoản; thành công thì chuyển sang trang đăng nhập,
     * điền sẵn tên đăng nhập.
     *
     * @param form dữ liệu form đăng ký
     * @param result kết quả kiểm tra hợp lệ của form
     * @param model dữ liệu gửi sang giao diện
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return form kèm lỗi hoặc chuyển hướng tới /login
     */
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "public/register";
        }
        try {
            accountService.register(form);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "public/register";
        }
        ra.addFlashAttribute("success", "Đăng ký thành công! Hãy đăng nhập bằng tài khoản vừa tạo.");
        ra.addAttribute("username", form.getUsername().trim());
        return "redirect:/login";
    }
}
