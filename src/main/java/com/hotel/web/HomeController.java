package com.hotel.web;

import com.hotel.model.Review;
import com.hotel.model.RoomType;
import com.hotel.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.util.List;

/** Trang công khai: thông tin khách sạn, loại phòng, chi tiết loại phòng và đánh giá. */
@Controller
public class HomeController {

    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     */
    public HomeController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * GET /: trang chủ gồm loại phòng, tiện nghi, 6 đánh giá mới nhất và form tìm phòng (mặc định hôm nay → ngày
     * mai).
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang public/home
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("roomTypes", catalogService.listRoomTypes());
        model.addAttribute("amenities", catalogService.listAmenities());
        model.addAttribute("reviews", catalogService.listVisibleReviews().stream().limit(6).toList());
        model.addAttribute("checkIn", LocalDate.now());
        model.addAttribute("checkOut", LocalDate.now().plusDays(1));
        return "public/home";
    }

    /**
     * GET /room-types/{id}: chi tiết một loại phòng và các đánh giá liên quan.
     *
     * @param id mã loại phòng
     * @param model dữ liệu gửi sang giao diện
     * @return trang public/room-type
     */
    @GetMapping("/room-types/{id}")
    public String roomType(@PathVariable Long id, Model model) {
        RoomType type = catalogService.getRoomType(id);
        List<Review> reviews = catalogService.listVisibleReviewsOf(id);
        model.addAttribute("type", type);
        model.addAttribute("reviews", reviews);
        model.addAttribute("checkIn", LocalDate.now());
        model.addAttribute("checkOut", LocalDate.now().plusDays(1));
        return "public/room-type";
    }
}
