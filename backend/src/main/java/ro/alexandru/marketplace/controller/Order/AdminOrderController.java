package ro.alexandru.marketplace.controller.Order;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Common.PageResponse;
import ro.alexandru.marketplace.dto.Orders.OrderResponse;
import ro.alexandru.marketplace.dto.Orders.OrderStatusRequest;
import ro.alexandru.marketplace.entity.Order.OrderStatus;
import ro.alexandru.marketplace.service.Order.OrderService;

@RestController
@RequestMapping("/api/admin/orders")     // ADMIN only (see SecurityConfig)
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    //toate comenzile, cele mai noi primele; ?status=PLACED este optional
    @GetMapping
    public PageResponse<OrderResponse> getOrders(@RequestParam(required = false) OrderStatus status,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return orderService.getAllOrders(status, page, size);
    }

    //trimisa, livrata sau anulata
    @PutMapping("/{id}/status")
    public OrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return orderService.changeStatus(id, request.status());
    }
}
