package ro.alexandru.marketplace.controller.Dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.alexandru.marketplace.dto.Dashboard.AdminDashboardResponse;
import ro.alexandru.marketplace.service.Dashboard.AdminDashboardService;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/admin/dashboard")     // ADMIN only (see SecurityConfig)
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    // ?month=2026-12 is optional; without it, the current month
    @GetMapping
    public AdminDashboardResponse getDashboard(@RequestParam(required = false) YearMonth month) {
        return adminDashboardService.getDashboard(month != null ? month : YearMonth.now());
    }
}
