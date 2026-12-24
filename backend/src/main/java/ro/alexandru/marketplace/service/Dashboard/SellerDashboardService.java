package ro.alexandru.marketplace.service.Dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.dto.Dashboard.DailySalesResponse;
import ro.alexandru.marketplace.dto.Dashboard.ProductSalesResponse;
import ro.alexandru.marketplace.dto.Dashboard.ProductStatsResponse;
import ro.alexandru.marketplace.dto.Dashboard.SellerDashboardResponse;
import ro.alexandru.marketplace.dto.Products.ProductResponse;
import ro.alexandru.marketplace.entity.Order.OrderItem;
import ro.alexandru.marketplace.repository.Order.OrderItemRepository;
import ro.alexandru.marketplace.repository.Product.ProductRepository;
import ro.alexandru.marketplace.service.Auth.CurrentUserService;
import ro.alexandru.marketplace.service.Product.ProductService;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static ro.alexandru.marketplace.service.Dashboard.SalesCalculator.*;

@Service
@RequiredArgsConstructor
public class SellerDashboardService {

    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public SellerDashboardResponse getDashboard(YearMonth month) {
        Long sellerId = currentUserService.get().id();

        // from the 1st of this month (included) to the 1st of the next month (not included)
        List<OrderItem> sales = orderItemRepository.findSellerSales(
                sellerId,
                month.atDay(1).atStartOfDay(),
                month.plusMonths(1).atDay(1).atStartOfDay());

        List<DailySalesResponse> days = salesByDay(sales);
        List<ProductSalesResponse> products = salesByProduct(sellerId, sales);

        DailySalesResponse bestDay = days.stream()
                .max(Comparator.comparing(DailySalesResponse::revenue))
                .orElse(null);

        // the list is sorted: the first one sold best
        ProductSalesResponse bestProduct = products.stream()
                .filter(product -> product.unitsSold() > 0)
                .findFirst()
                .orElse(null);

        // the last one on sale sold worst (0 sales count too, hidden products don't)
        List<ProductSalesResponse> onSale = products.stream()
                .filter(ProductSalesResponse::active)
                .toList();
        ProductSalesResponse worstProduct = onSale.size() < 2 ? null : onSale.getLast();

        return new SellerDashboardResponse(month, revenue(sales), units(sales), orderCount(sales),
                bestDay, bestProduct, worstProduct, days, products);
    }

    @Transactional(readOnly = true)
    public ProductStatsResponse getProductStats(Long productId, YearMonth month) {
        ProductResponse product = productService.getMyProduct(productId);   // 404 or 403 if it isn't mine

        List<OrderItem> allSales = orderItemRepository.findProductSales(productId);
        List<OrderItem> monthSales = allSales.stream()
                .filter(item -> YearMonth.from(item.getOrder().getCreatedAt()).equals(month))
                .toList();

        return new ProductStatsResponse(product, month,
                units(monthSales), revenue(monthSales),
                units(allSales), revenue(allSales),
                salesByDay(monthSales));
    }

    // starts from the seller's products, not from the sales, so products with 0 sales are here too
    private List<ProductSalesResponse> salesByProduct(Long sellerId, List<OrderItem> sales) {
        Map<Long, List<OrderItem>> byProduct = sales.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getId()));

        return productRepository.findBySellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(product -> toProductSales(product, byProduct.getOrDefault(product.getId(), List.of())))
                .sorted(Comparator.comparingInt(ProductSalesResponse::unitsSold)
                        .thenComparing(ProductSalesResponse::revenue)
                        .reversed())
                .toList();
    }
}
