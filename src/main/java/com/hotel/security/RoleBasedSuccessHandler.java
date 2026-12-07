package com.hotel.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Sau khi đăng nhập: quay lại trang đang xem dở (nếu có),
 * ngược lại chuyển đến trang chủ theo vai trò (Role.getHomeUrl()).
 */
@Component
public class RoleBasedSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    /** Nơi Spring lưu trang người dùng định mở trước khi bị yêu cầu đăng nhập. */
    private final RequestCache requestCache = new HttpSessionRequestCache();

    /**
     * Chạy sau khi đăng nhập thành công: nếu không có trang đang xem dở thì chuyển về trang chủ của vai trò
     * (Role.getHomeUrl()).
     *
     * @param request yêu cầu HTTP
     * @param response phản hồi HTTP
     * @param authentication thông tin người vừa đăng nhập
     * @throws ServletException lỗi xử lý servlet
     * @throws IOException lỗi ghi phản hồi
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        if (requestCache.getRequest(request, response) == null
                && authentication.getPrincipal() instanceof AppUserPrincipal principal) {
            getRedirectStrategy().sendRedirect(request, response, principal.getRole().getHomeUrl());
            return;
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
