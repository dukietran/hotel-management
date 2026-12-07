package com.hotel.web;

import com.hotel.dto.ServiceForm;
import com.hotel.model.BusinessException;
import com.hotel.model.ExtraService;
import com.hotel.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản lý danh mục dịch vụ và đơn giá. */
@Controller
@RequestMapping("/admin/services")
public class AdminServiceController {

    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     */
    public AdminServiceController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * GET /admin/services: danh sách dịch vụ và form thêm mới.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/services
     */
    @GetMapping
    public String list(Model model) {
        return page(new ServiceForm(), model);
    }

    /**
     * GET /admin/services/{id}/edit: nạp dịch vụ vào form để sửa.
     *
     * @param id mã dịch vụ
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/services
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        ExtraService service = catalogService.getService(id);
        ServiceForm form = new ServiceForm();
        form.setId(service.getId());
        form.setName(service.getName());
        form.setUnit(service.getUnit());
        form.setUnitPrice(service.getUnitPrice());
        return page(form, model);
    }

    /**
     * POST /admin/services/save: thêm mới hoặc cập nhật dịch vụ. Nếu dữ liệu sai (BusinessException), hiển thị lại
     * form kèm thông báo lỗi; nếu đúng, chuyển về danh sách kèm thông báo thành công.
     *
     * @param form dữ liệu form
     * @param model dữ liệu gửi sang giao diện
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return trang danh sách hoặc form kèm lỗi
     */
    @PostMapping("/save")
    public String save(@ModelAttribute("form") ServiceForm form, Model model, RedirectAttributes ra) {
        try {
            ExtraService saved = catalogService.saveService(form);
            ra.addFlashAttribute("success", "Đã lưu dịch vụ \"" + saved.getName() + "\".");
            return "redirect:/admin/services";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return page(form, model);
        }
    }

    /**
     * POST /admin/services/{id}/toggle: ngừng bán hoặc mở bán lại dịch vụ.
     *
     * @param id mã dịch vụ
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.toggleService(id);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái dịch vụ.");
        return "redirect:/admin/services";
    }

    /**
     * POST /admin/services/{id}/delete: xóa dịch vụ chưa có khách dùng.
     *
     * @param id mã dịch vụ
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.deleteService(id);
        ra.addFlashAttribute("success", "Đã xóa dịch vụ.");
        return "redirect:/admin/services";
    }

    /**
     * Chuẩn bị dữ liệu chung của trang dịch vụ: form và danh sách.
     *
     * @param form form đang hiển thị
     * @param model dữ liệu gửi sang giao diện
     * @return tên trang admin/services
     */
    private String page(ServiceForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("services", catalogService.listServices());
        return "admin/services";
    }
}
