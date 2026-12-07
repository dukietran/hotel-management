package com.hotel.web;

import com.hotel.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Thống kê doanh thu theo ngày / tháng và công suất phòng (quản lý). */
@Controller
@RequestMapping("/admin")
public class AdminReportController {

    /** Nghiệp vụ báo cáo thống kê. */
    private final ReportService reportService;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param reportService nghiệp vụ báo cáo thống kê
     */
    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * GET /admin: chuyển về trang báo cáo.
     *
     * @return chuyển hướng tới /admin/reports
     */
    @GetMapping({"", "/"})
    public String index() {
        return "redirect:/admin/reports";
    }

    /**
     * GET /admin/reports: báo cáo doanh thu theo ngày và 12 tháng, công suất phòng, thống kê theo loại phòng; khoảng
     * ngày giới hạn 7–90.
     *
     * @param days số ngày cần xem, mặc định 30
     * @param model dữ liệu gửi sang giao diện
     * @return trang admin/reports
     */
    @GetMapping("/reports")
    public String reports(@RequestParam(defaultValue = "30") int days, Model model) {
        int range = Math.max(7, Math.min(90, days));
        List<ReportService.ChartPoint> revenueByDay = reportService.revenueByDay(range);
        List<ReportService.ChartPoint> occupancyByDay = reportService.occupancyByDay(range);
        double avgOccupancy = occupancyByDay.stream().mapToInt(ReportService.ChartPoint::getPercent).average().orElse(0);
        model.addAttribute("days", range);
        model.addAttribute("revenueByDay", revenueByDay);
        model.addAttribute("revenueRange", reportService.sumOf(revenueByDay));
        model.addAttribute("revenueByMonth", reportService.revenueByMonth(12));
        model.addAttribute("occupancyByDay", occupancyByDay);
        model.addAttribute("avgOccupancy", Math.round(avgOccupancy));
        model.addAttribute("roomTypeStats", reportService.roomTypeStats(range));
        model.addAttribute("revenueMonth", reportService.revenueThisMonth());
        model.addAttribute("occupancyToday", reportService.occupancyToday());
        model.addAttribute("pendingCount", reportService.pendingBookings().size());
        model.addAttribute("inHouseCount", reportService.inHouse().size());
        return "admin/reports";
    }
}
