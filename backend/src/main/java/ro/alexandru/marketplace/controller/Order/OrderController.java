package ro.alexandru.marketplace.controller.Order;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Orders.CheckoutRequest;
import ro.alexandru.marketplace.dto.Orders.OrderResponse;
import ro.alexandru.marketplace.service.Order.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    //transforma cosul in comanda
    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(request);
    }

    //comenzile mele
    @GetMapping("/my")
    public List<OrderResponse> getMyOrders() {
        return orderService.getMyOrders();
    }

    //o comanda de-a mea
    @GetMapping("/my/{id}")
    public OrderResponse getMyOrder(@PathVariable Long id) {
        return orderService.getMyOrder(id);
    }

    //anuleaza comanda (doar cat timp e PLACED)
    @PutMapping("/my/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }
}