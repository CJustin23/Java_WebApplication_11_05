package ra.edu.project.controller;

import ra.edu.project.dto.response.ReportDTO;
import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.service.ReportService;
import ra.edu.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;


    @GetMapping("/reports")
    public String reports(@RequestParam(defaultValue = "0") int year,
                          @RequestParam(defaultValue = "0") int month,
                          Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        ReportDTO stats = reportService.getDashboardStats();
        model.addAttribute("stats", stats);

        if (year > 0 && month > 0) {
            ReportDTO revenueReport = reportService.getRevenueReport(year, month);
            model.addAttribute("revenueReport", revenueReport);
        }

        model.addAttribute("currentYear", year > 0 ? year : java.time.LocalDate.now().getYear());
        model.addAttribute("currentMonth", month > 0 ? month : java.time.LocalDate.now().getMonthValue());

        return "admin/reports";
    }
}