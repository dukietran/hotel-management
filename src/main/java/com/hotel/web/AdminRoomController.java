package com.hotel.web;

import com.hotel.dto.RoomForm;
import com.hotel.dto.RoomTypeForm;
import com.hotel.model.BusinessException;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/** Quản lý loại phòng, phòng và tiện nghi. */
@Controller
@RequestMapping("/admin")
public class AdminRoomController {

    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     */
    public AdminRoomController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // ------------------------------------------------------------------ loại phòng

    /**
     * GET /admin/room-types: danh sách loại phòng kèm số phòng của từng loại.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/room-types
     */
    @GetMapping("/room-types")
    public String roomTypes(Model model) {
        Map<Long, Long> roomCounts = new LinkedHashMap<>();
        catalogService.listRoomTypes().forEach(t -> roomCounts.put(t.getId(), catalogService.countRoomsOfType(t.getId())));
        model.addAttribute("roomTypes", catalogService.listRoomTypes());
        model.addAttribute("roomCounts", roomCounts);
        return "admin/room-types";
    }

    /**
     * GET /admin/room-types/new: form thêm loại phòng.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/room-type-form
     */
    @GetMapping("/room-types/new")
    public String newRoomType(Model model) {
        return roomTypeForm(new RoomTypeForm(), model);
    }

    /**
     * GET /admin/room-types/{id}/edit: nạp loại phòng và các tiện nghi đã chọn vào form để sửa.
     *
     * @param id mã loại phòng
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/room-type-form
     */
    @GetMapping("/room-types/{id}/edit")
    public String editRoomType(@PathVariable Long id, Model model) {
        RoomType type = catalogService.getRoomType(id);
        RoomTypeForm form = new RoomTypeForm();
        form.setId(type.getId());
        form.setName(type.getName());
        form.setDescription(type.getDescription());
        form.setBasePrice(type.getBasePrice());
        form.setCapacity(type.getCapacity());
        form.setImageUrl(type.getImageUrl());
        type.getAmenities().forEach(a -> form.getAmenityIds().add(a.getId()));
        return roomTypeForm(form, model);
    }

    /**
     * POST /admin/room-types/save: thêm mới hoặc cập nhật loại phòng. Nếu dữ liệu sai (BusinessException), hiển thị
     * lại form kèm thông báo lỗi; nếu đúng, chuyển về danh sách kèm thông báo thành công.
     *
     * @param form dữ liệu form
     * @param model dữ liệu gửi sang giao diện
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return trang danh sách hoặc form kèm lỗi
     */
    @PostMapping("/room-types/save")
    public String saveRoomType(@ModelAttribute("form") RoomTypeForm form, Model model, RedirectAttributes ra) {
        try {
            RoomType saved = catalogService.saveRoomType(form);
            ra.addFlashAttribute("success", "Đã lưu loại phòng \"" + saved.getName() + "\".");
            return "redirect:/admin/room-types";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return roomTypeForm(form, model);
        }
    }

    /**
     * POST /admin/room-types/{id}/delete: xóa loại phòng chưa có phòng nào.
     *
     * @param id mã loại phòng
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/room-types/{id}/delete")
    public String deleteRoomType(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.deleteRoomType(id);
        ra.addFlashAttribute("success", "Đã xóa loại phòng.");
        return "redirect:/admin/room-types";
    }

    /**
     * Chuẩn bị dữ liệu của form loại phòng: form và danh sách tiện nghi để tích chọn.
     *
     * @param form form đang hiển thị
     * @param model dữ liệu gửi sang giao diện
     * @return tên trang admin/room-type-form
     */
    private String roomTypeForm(RoomTypeForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("amenities", catalogService.listAmenities());
        return "admin/room-type-form";
    }

    // ------------------------------------------------------------------ phòng

    /**
     * GET /admin/rooms: danh sách phòng và form thêm phòng.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/rooms
     */
    @GetMapping("/rooms")
    public String rooms(Model model) {
        return roomsPage(new RoomForm(), model);
    }

    /**
     * GET /admin/rooms/{id}/edit: nạp phòng vào form để sửa.
     *
     * @param id mã phòng
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/rooms
     */
    @GetMapping("/rooms/{id}/edit")
    public String editRoom(@PathVariable Long id, Model model) {
        Room room = catalogService.getRoom(id);
        RoomForm form = new RoomForm();
        form.setId(room.getId());
        form.setRoomNumber(room.getRoomNumber());
        form.setFloor(room.getFloor());
        form.setRoomTypeId(room.getRoomType().getId());
        return roomsPage(form, model);
    }

    /**
     * POST /admin/rooms/save: thêm mới hoặc cập nhật phòng. Nếu dữ liệu sai (BusinessException), hiển thị lại form
     * kèm thông báo lỗi; nếu đúng, chuyển về danh sách kèm thông báo thành công.
     *
     * @param form dữ liệu form
     * @param model dữ liệu gửi sang giao diện
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return trang danh sách hoặc form kèm lỗi
     */
    @PostMapping("/rooms/save")
    public String saveRoom(@ModelAttribute("form") RoomForm form, Model model, RedirectAttributes ra) {
        try {
            Room saved = catalogService.saveRoom(form);
            ra.addFlashAttribute("success", "Đã lưu phòng " + saved.getRoomNumber() + ".");
            return "redirect:/admin/rooms";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return roomsPage(form, model);
        }
    }

    /**
     * POST /admin/rooms/{id}/delete: xóa phòng chưa từng được đặt.
     *
     * @param id mã phòng
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/rooms/{id}/delete")
    public String deleteRoom(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.deleteRoom(id);
        ra.addFlashAttribute("success", "Đã xóa phòng.");
        return "redirect:/admin/rooms";
    }

    /**
     * Chuẩn bị dữ liệu chung của trang phòng: form, danh sách phòng, danh sách loại phòng.
     *
     * @param form form đang hiển thị
     * @param model dữ liệu gửi sang giao diện
     * @return tên trang admin/rooms
     */
    private String roomsPage(RoomForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("rooms", catalogService.listRooms());
        model.addAttribute("roomTypes", catalogService.listRoomTypes());
        return "admin/rooms";
    }

    // ------------------------------------------------------------------ tiện nghi

    /**
     * GET /admin/amenities: danh sách tiện nghi.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/amenities
     */
    @GetMapping("/amenities")
    public String amenities(Model model) {
        model.addAttribute("amenities", catalogService.listAmenities());
        return "admin/amenities";
    }

    /**
     * POST /admin/amenities: thêm tiện nghi mới.
     *
     * @param name tên tiện nghi
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách tiện nghi
     */
    @PostMapping("/amenities")
    public String addAmenity(@RequestParam String name, RedirectAttributes ra) {
        catalogService.addAmenity(name);
        ra.addFlashAttribute("success", "Đã thêm tiện nghi \"" + name.trim() + "\".");
        return "redirect:/admin/amenities";
    }

    /**
     * POST /admin/amenities/{id}/delete: xóa tiện nghi (gỡ khỏi các loại phòng trước).
     *
     * @param id mã tiện nghi
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về danh sách tiện nghi
     */
    @PostMapping("/amenities/{id}/delete")
    public String deleteAmenity(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.deleteAmenity(id);
        ra.addFlashAttribute("success", "Đã xóa tiện nghi.");
        return "redirect:/admin/amenities";
    }
}
