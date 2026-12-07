package com.hotel.web;

import com.hotel.model.Room;
import com.hotel.service.CatalogService;
import com.hotel.service.FrontDeskService;
import com.hotel.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Bảng điều khiển lễ tân và sơ đồ / tình trạng phòng. */
@Controller
@RequestMapping("/staff")
public class StaffController {

    /** Nghiệp vụ báo cáo thống kê. */
    private final ReportService reportService;
    /** Nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
    private final CatalogService catalogService;
    /** Nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, thu tiền. */
    private final FrontDeskService frontDeskService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param reportService nghiệp vụ báo cáo thống kê
     * @param catalogService nghiệp vụ danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá
     * @param frontDeskService nghiệp vụ quầy lễ tân: nhận phòng, dịch vụ, trả phòng, thu tiền
     */
    public StaffController(ReportService reportService, CatalogService catalogService,
                           FrontDeskService frontDeskService) {
        this.reportService = reportService;
        this.catalogService = catalogService;
        this.frontDeskService = frontDeskService;
    }

    /**
     * GET /staff: tổng quan hôm nay gồm khách đến, khách đi, khách đang ở, đơn chờ xác nhận, tình trạng phòng, công
     * suất và doanh thu trong ngày.
     *
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/dashboard
     */
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("arrivals", reportService.arrivalsToday());
        model.addAttribute("departures", reportService.departuresToday());
        model.addAttribute("inHouse", reportService.inHouse());
        model.addAttribute("pending", reportService.pendingBookings());
        model.addAttribute("statusCounts", reportService.roomStatusCounts());
        model.addAttribute("totalRooms", reportService.totalRooms());
        model.addAttribute("occupancy", reportService.occupancyToday());
        model.addAttribute("revenueToday", reportService.revenueToday());
        model.addAttribute("today", LocalDate.now());
        return "staff/dashboard";
    }

    /**
     * GET /staff/rooms: sơ đồ phòng theo tầng cho một ngày bất kỳ: phòng nào có đơn (tên khách, ngày ở), phòng nào
     * trống.
     *
     * @param date ngày cần xem, mặc định hôm nay
     * @param model dữ liệu gửi sang giao diện
     * @return trang staff/rooms
     */
    @GetMapping("/rooms")
    public String rooms(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        Model model) {
        LocalDate day = date != null ? date : LocalDate.now();
        List<Room> rooms = catalogService.listRooms();
        Map<Integer, List<Room>> floors = rooms.stream()
                .collect(Collectors.groupingBy(Room::getFloor, TreeMap::new, Collectors.toList()));
        model.addAttribute("floors", floors);
        model.addAttribute("bookingByRoom", reportService.roomBookingsOn(day));
        model.addAttribute("statusCounts", reportService.roomStatusCounts());
        model.addAttribute("date", day);
        model.addAttribute("isToday", day.equals(LocalDate.now()));
        return "staff/rooms";
    }

    /**
     * POST /staff/rooms/{id}/ready: chuyển phòng sang Sẵn sàng.
     *
     * @param id mã phòng
     * @param date ngày đang xem trên sơ đồ, để quay lại đúng ngày
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về sơ đồ phòng
     */
    @PostMapping("/rooms/{id}/ready")
    public String markReady(@PathVariable Long id, @RequestParam(required = false) String date, RedirectAttributes ra) {
        frontDeskService.markRoomReady(id);
        ra.addFlashAttribute("success", "Đã cập nhật phòng sang \"Sẵn sàng\".");
        return redirectToBoard(date, ra);
    }

    /**
     * POST /staff/rooms/{id}/maintenance: chuyển phòng sang Bảo trì.
     *
     * @param id mã phòng
     * @param date ngày đang xem trên sơ đồ
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuyển hướng về sơ đồ phòng
     */
    @PostMapping("/rooms/{id}/maintenance")
    public String markMaintenance(@PathVariable Long id, @RequestParam(required = false) String date,
                                  RedirectAttributes ra) {
        frontDeskService.markRoomMaintenance(id);
        ra.addFlashAttribute("success", "Đã chuyển phòng sang \"Bảo trì\".");
        return redirectToBoard(date, ra);
    }

    /**
     * Quay lại sơ đồ phòng, giữ ngày đang xem.
     *
     * @param date ngày đang xem, có thể trống
     * @param ra thông báo gửi sang trang sau khi chuyển hướng
     * @return chuỗi chuyển hướng
     */
    private String redirectToBoard(String date, RedirectAttributes ra) {
        if (date != null && !date.isBlank()) {
            ra.addAttribute("date", date);
        }
        return "redirect:/staff/rooms";
    }
}
