package ro.alexandru.marketplace.controller.Dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Dashboard.ProductStatsResponse;
import ro.alexandru.marketplace.dto.Dashboard.SellerDashboardResponse;
import ro.alexandru.marketplace.service.Dashboard.SellerDashboardService;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/seller/dashboard")     // SELLER only (see SecurityConfig)
@RequiredArgsConstructor
public class SellerDashboardController {

    private final SellerDashboardService sellerDashboardService;

    // ?month=2026-12 is optional; without it, the current month
    @GetMapping
    public SellerDashboardResponse getDashboard(@RequestParam(required = false) YearMonth month) {
        return sellerDashboardService.getDashboard(month != null ? month : YearMonth.now());
    }

    // the statistics of one product
    @GetMapping("/products/{id}")
    public ProductStatsResponse getProductStats(@PathVariable Long id,
                                                @RequestParam(required = false) YearMonth month) {
        return sellerDashboardService.getProductStats(id, month != null ? month : YearMonth.now());
    }
}