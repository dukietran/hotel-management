package com.hotel.web;

import com.hotel.model.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;

/**
 * Lỗi nghiệp vụ ở bất kỳ controller nào: quay lại trang trước và hiện thông báo lỗi
 * (thay vì trang lỗi kỹ thuật).
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    /**
     * Bắt mọi BusinessException ném ra từ controller: lưu thông báo lỗi vào flash và quay lại trang trước.
     *
     * @param ex lỗi nghiệp vụ
     * @param request yêu cầu HTTP
     * @return chuỗi chuyển hướng về trang trước
     */
    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("error", ex.getMessage());
        return "redirect:" + backTarget(request);
    }

    /**
     * Trang để quay lại: lấy đường dẫn trong header Referer (chỉ giữ path + query để không chuyển hướng ra site khác).
     * Nếu trang GET bị lỗi chính là trang trước đó thì về trang mặc định, tránh vòng lặp chuyển hướng.
     */
    private String backTarget(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return fallback(request);
        }
        try {
            URI uri = URI.create(referer);
            String path = uri.getRawPath();
            String contextPath = request.getContextPath();
            if (path == null || path.isEmpty()) {
                return fallback(request);
            }
            if (!contextPath.isEmpty() && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
            if (path.startsWith("/login")) {
                return fallback(request);
            }
            String current = request.getRequestURI().substring(contextPath.length());
            if ("GET".equalsIgnoreCase(request.getMethod()) && path.equals(current)) {
                return fallback(request);
            }
            return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException ex) {
            return fallback(request);
        }
    }

    /**
     * Trang mặc định khi không quay lại được trang trước: chọn theo khu vực đường dẫn (admin, staff, my...).
     *
     * @param request yêu cầu HTTP
     * @return đường dẫn trang mặc định
     */
    private String fallback(HttpServletRequest request) {
        String uri = request.getRequestURI().substring(request.getContextPath().length());
        if (uri.startsWith("/admin")) {
            return "/admin/reports";
        }
        if (uri.startsWith("/staff")) {
            return "/staff";
        }
        if (uri.startsWith("/my")) {
            return "/my/bookings";
        }
        if (uri.startsWith("/booking")) {
            return "/rooms/search";
        }
        return "/";
    }
}
