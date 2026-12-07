package com.hotel.web;

import com.hotel.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản lý đánh giá: ẩn / hiện đánh giá không phù hợp. */
@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     */
    public AdminReviewController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * GET /admin/reviews: danh sách mọi đánh giá để kiểm duyệt.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/reviews
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("reviews", catalogService.listReviews());
        return "admin/reviews";
    }

    /**
     * POST /admin/reviews/{id}/hide: ẩn đánh giá khỏi trang chủ.
     *
     * @param id mã đánh giá
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/hide")
    public String hide(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.setReviewHidden(id, true);
        ra.addFlashAttribute("success", "Đã ẩn đánh giá.");
        return "redirect:/admin/reviews";
    }

    /**
     * POST /admin/reviews/{id}/show: hiện lại đánh giá.
     *
     * @param id mã đánh giá
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/show")
    public String show(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.setReviewHidden(id, false);
        ra.addFlashAttribute("success", "Đã hiện lại đánh giá.");
        return "redirect:/admin/reviews";
    }
}
