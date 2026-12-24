package ro.alexandru.marketplace.service.Dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.dto.Dashboard.AdminDashboardResponse;
import ro.alexandru.marketplace.dto.Dashboard.DailySalesResponse;
import ro.alexandru.marketplace.dto.Dashboard.ProductSalesResponse;
import ro.alexandru.marketplace.dto.Dashboard.SellerSalesResponse;
import ro.alexandru.marketplace.entity.Order.OrderItem;
import ro.alexandru.marketplace.entity.Order.OrderStatus;
import ro.alexandru.marketplace.entity.User.Role;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.repository.Order.OrderItemRepository;
import ro.alexandru.marketplace.repository.Order.OrderRepository;
import ro.alexandru.marketplace.repository.Product.ProductRepository;
import ro.alexandru.marketplace.repository.User.UserRepository;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private static final int TOP = 5;

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard(YearMonth month) {
        // the sales of ALL sellers in this month
        List<OrderItem> sales = orderItemRepository.findAllSales(
                month.atDay(1).atStartOfDay(),
                month.plusMonths(1).atDay(1).atStartOfDay());

        List<DailySalesResponse> days = SalesCalculator.salesByDay(sales);
        DailySalesResponse bestDay = days.stream()
                .max(Comparator.comparing(DailySalesResponse::revenue))
                .orElse(null);

        return new AdminDashboardResponse(
                month,
                SalesCalculator.revenue(sales),
                SalesCalculator.units(sales),
                SalesCalculator.orderCount(sales),
                bestDay,
                days,
                topProducts(sales),
                topSellers(sales),
                orderRepository.countByStatus(OrderStatus.PLACED),
                userRepository.countBySellerRequestTrue(),
                userRepository.count(),
                userRepository.countByRole(Role.BUYER),
                userRepository.countByRole(Role.SELLER),
                productRepository.countByActiveTrue());
    }

    private List<ProductSalesResponse> topProducts(List<OrderItem> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getId()))
                .values().stream()
                // every group has at least one sale, and all of them are of the same product
                .map(group -> SalesCalculator.toProductSales(group.getFirst().getProduct(), group))
                .sorted(Comparator.comparingInt(ProductSalesResponse::unitsSold)
                        .thenComparing(ProductSalesResponse::revenue)
                        .reversed())
                .limit(TOP)
                .toList();
    }

    private List<SellerSalesResponse> topSellers(List<OrderItem> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getSeller().getId()))
                .values().stream()
                .map(group -> {
                    User seller = group.getFirst().getProduct().getSeller();
                    return new SellerSalesResponse(seller.getId(), seller.getFullName(),
                            SalesCalculator.units(group), SalesCalculator.revenue(group));
                })
                .sorted(Comparator.comparing(SellerSalesResponse::revenue).reversed())
                .limit(TOP)
                .toList();
    }
}
