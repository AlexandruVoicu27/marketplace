package ro.alexandru.marketplace.service.Dashboard;

import ro.alexandru.marketplace.dto.Dashboard.DailySalesResponse;
import ro.alexandru.marketplace.dto.Dashboard.ProductSalesResponse;
import ro.alexandru.marketplace.entity.Order.OrderItem;
import ro.alexandru.marketplace.entity.Product.Product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// the calculations used by both dashboards (seller and admin)
final class SalesCalculator {

    private SalesCalculator() {
    }

    static int units(List<OrderItem> sales) {
        return sales.stream().mapToInt(OrderItem::getQuantity).sum();
    }

    // the price saved in the order, not the price of the product today
    static BigDecimal revenue(List<OrderItem> sales) {
        return sales.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // two products from the same order = one order
    static long orderCount(List<OrderItem> sales) {
        return sales.stream()
                .map(item -> item.getOrder().getId())
                .distinct()
                .count();
    }

    // groups the sales by date; TreeMap keeps the days in order
    static List<DailySalesResponse> salesByDay(List<OrderItem> sales) {
        Map<LocalDate, List<OrderItem>> byDay = sales.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getOrder().getCreatedAt().toLocalDate(),
                        TreeMap::new,
                        Collectors.toList()));

        return byDay.entrySet().stream()
                .map(day -> new DailySalesResponse(day.getKey(), units(day.getValue()), revenue(day.getValue())))
                .toList();
    }

    static ProductSalesResponse toProductSales(Product product, List<OrderItem> sales) {
        return new ProductSalesResponse(
                product.getId(),
                product.getName(),
                product.getImageUrl(),
                product.isActive(),
                product.getStock(),
                units(sales),
                revenue(sales));
    }
}
