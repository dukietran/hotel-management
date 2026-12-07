package com.hotel.web;

import com.hotel.dto.PasswordForm;
import com.hotel.dto.ProfileForm;
import com.hotel.model.Customer;
import com.hotel.model.User;
import com.hotel.security.AppUserPrincipal;
import com.hotel.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Cập nhật thông tin cá nhân và đổi mật khẩu (mọi người dùng đã đăng nhập). */
@Controller
@RequestMapping("/account")
public class AccountController {

    /** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản. */
    private final AccountService accountService;

    /**
     * Nơi lưu thông tin đăng nhập trong phiên HTTP, dùng để cập nhật lại họ tên trên thanh menu sau khi sửa hồ sơ.
     */
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param accountService nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, nhân viên, khóa tài khoản
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * GET /account/profile: hiển thị form hồ sơ, điền sẵn thông tin hiện tại của người đang đăng nhập.
     *
     * @param me người đang đăng nhập
     * @param model dữ liệu gửi sang giao diện
     * @return trang account/profile
     */
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal AppUserPrincipal me, Model model) {
        User user = accountService.getUser(me.getId());
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());
        if (user instanceof Customer customer) {
            form.setIdCardNo(customer.getIdCardNo());
        }
        model.addAttribute("user", user);
        model.addAttribute("isCustomer", user instanceof Customer);
        model.addAttribute("form", form);
        return "account/profile";
    }

    /**
     * POST /account/profile: lưu hồ sơ rồi làm mới thông tin đăng nhập trong phiên.
     *
     * @param me người đang đăng nhập
     * @param form dữ liệu form hồ sơ
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @param request yêu cầu HTTP
     * @param response phản hồi HTTP
     * @return chuyển hướng về /account/profile
     */
    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal AppUserPrincipal me,
                                @ModelAttribute("form") ProfileForm form, RedirectAttributes ra,
                                HttpServletRequest request, HttpServletResponse response) {
        accountService.updateProfile(me.getId(), form);
        refreshPrincipal(me.getId(), request, response);
        ra.addFlashAttribute("success", "Đã cập nhật thông tin cá nhân.");
        return "redirect:/account/profile";
    }

    /**
     * GET /account/password: hiển thị form đổi mật khẩu.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang account/password
     */
    @GetMapping("/password")
    public String passwordForm(Model model) {
        model.addAttribute("form", new PasswordForm());
        return "account/password";
    }

    /**
     * POST /account/password: đổi mật khẩu của người đang đăng nhập.
     *
     * @param me người đang đăng nhập
     * @param form mật khẩu hiện tại, mật khẩu mới, nhập lại
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về /account/password
     */
    @PostMapping("/password")
    public String changePassword(@AuthenticationPrincipal AppUserPrincipal me,
                                 @ModelAttribute("form") PasswordForm form, RedirectAttributes ra) {
        accountService.changePassword(me.getId(), form);
        ra.addFlashAttribute("success", "Đã đổi mật khẩu.");
        return "redirect:/account/password";
    }

    /** Cập nhật thông tin người dùng đang đăng nhập trong phiên (để thanh điều hướng hiện họ tên mới). */
    private void refreshPrincipal(Long userId, HttpServletRequest request, HttpServletResponse response) {
        AppUserPrincipal updated = new AppUserPrincipal(accountService.getUser(userId));
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                updated, current == null ? null : current.getCredentials(), updated.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
