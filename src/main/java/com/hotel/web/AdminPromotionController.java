package com.hotel.web;

import com.hotel.dto.PromotionForm;
import com.hotel.model.BusinessException;
import com.hotel.model.DiscountType;
import com.hotel.model.Promotion;
import com.hotel.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Quản lý chương trình khuyến mãi và mã giảm giá. */
@Controller
@RequestMapping("/admin/promotions")
public class AdminPromotionController {

    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     */
    public AdminPromotionController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * GET /admin/promotions: danh sách khuyến mãi và form thêm mới (mặc định hiệu lực từ hôm nay đến một tháng sau).
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/promotions
     */
    @GetMapping
    public String list(Model model) {
        PromotionForm form = new PromotionForm();
        form.setValidFrom(LocalDate.now());
        form.setValidTo(LocalDate.now().plusMonths(1));
        return page(form, model);
    }

    /**
     * GET /admin/promotions/{id}/edit: nạp khuyến mãi vào form để sửa.
     *
     * @param id mã khuyến mãi
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/promotions
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Promotion p = catalogService.getPromotion(id);
        PromotionForm form = new PromotionForm();
        form.setId(p.getId());
        form.setCode(p.getCode());
        form.setDescription(p.getDescription());
        form.setDiscountType(p.getDiscountType());
        form.setDiscountValue(p.getDiscountValue());
        form.setValidFrom(p.getValidFrom());
        form.setValidTo(p.getValidTo());
        return page(form, model);
    }

    /**
     * POST /admin/promotions/save: thêm mới hoặc cập nhật khuyến mãi. Nếu dữ liệu sai (BusinessException), hiển thị
     * lại form kèm thông báo lỗi; nếu đúng, chuyển về danh sách kèm thông báo thành công.
     *
     * @param form dữ liệu form
     * @param model dữ liệu gửi sang giao diện
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return trang danh sách hoặc form kèm lỗi
     */
    @PostMapping("/save")
    public String save(@ModelAttribute("form") PromotionForm form, Model model, RedirectAttributes ra) {
        try {
            Promotion saved = catalogService.savePromotion(form);
            ra.addFlashAttribute("success", "Đã lưu mã khuyến mãi " + saved.getCode() + ".");
            return "redirect:/admin/promotions";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return page(form, model);
        }
    }

    /**
     * POST /admin/promotions/{id}/toggle: bật hoặc tắt mã khuyến mãi.
     *
     * @param id mã khuyến mãi
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.togglePromotion(id);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái khuyến mãi.");
        return "redirect:/admin/promotions";
    }

    /**
     * POST /admin/promotions/{id}/delete: xóa mã khuyến mãi chưa được dùng.
     *
     * @param id mã khuyến mãi
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.deletePromotion(id);
        ra.addFlashAttribute("success", "Đã xóa mã khuyến mãi.");
        return "redirect:/admin/promotions";
    }

    /**
     * Chuẩn bị dữ liệu chung của trang khuyến mãi: form, danh sách, các cách giảm, ngày hôm nay.
     *
     * @param form form đang hiển thị
     * @param model dữ liệu gửi sang giao diện
     * @return tên trang admin/promotions
     */
    private String page(PromotionForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("promotions", catalogService.listPromotions());
        model.addAttribute("discountTypes", DiscountType.values());
        model.addAttribute("today", LocalDate.now());
        return "admin/promotions";
    }
}
