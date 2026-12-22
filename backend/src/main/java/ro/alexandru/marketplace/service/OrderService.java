package ro.alexandru.marketplace.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.cache.CachedUser;
import ro.alexandru.marketplace.dto.Orders.CheckoutRequest;
import ro.alexandru.marketplace.dto.Orders.OrderResponse;
import ro.alexandru.marketplace.entity.Cart.Cart;
import ro.alexandru.marketplace.entity.Cart.CartItem;
import ro.alexandru.marketplace.entity.Order.Order;
import ro.alexandru.marketplace.entity.Order.OrderItem;
import ro.alexandru.marketplace.entity.Order.OrderStatus;
import ro.alexandru.marketplace.entity.Product;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.Cart.CartRepository;
import ro.alexandru.marketplace.repository.Order.OrderRepository;
import ro.alexandru.marketplace.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    // cart -> order. One transaction: if anything fails, NOTHING is saved
    // (no order, the stock stays the same, the cart stays full)
    @Transactional
    public OrderResponse checkout(CheckoutRequest request) {
        CachedUser user = currentUserService.get();

        Cart cart = cartRepository.findByUserId(user.id())
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new BadRequestException("Your cart is empty"));

        Order order = new Order();                 // status starts as PLACED
        order.setBuyer(userRepository.getReferenceById(user.id()));
        order.setShippingAddress(request.shippingAddress().trim());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            // things may have changed since the product was added to the cart
            if (!product.isActive()) {
                throw new BadRequestException("'" + product.getName() + "' is no longer available, remove it from the cart");
            }
            if (quantity > product.getStock()) {
                throw new BadRequestException("Only " + product.getStock() + " left of '" + product.getName() + "'");
            }

            product.setStock(product.getStock() - quantity);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(product.getPrice());   // copy the price: later changes don't affect this order
            order.getItems().add(orderItem);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }
        order.setTotalPrice(total);                // computed here, never sent by the browser

        orderRepository.save(order);               // cascade saves the items too
        cart.getItems().clear();

        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        CachedUser user = currentUserService.get();
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(user.id()).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(Long id) {
        return OrderResponse.from(findMyOrder(id));
    }

    // only before shipping; the products go back in stock
    @Transactional
    public OrderResponse cancel(Long id) {
        Order order = findMyOrder(id);

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Only a PLACED order can be canceled, this one is " + order.getStatus());
        }

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELED);
        return OrderResponse.from(order);
    }

    // someone else's order gives 404, exactly like one that doesnt exist
    private Order findMyOrder(Long id) {
        CachedUser user = currentUserService.get();
        return orderRepository.findByIdAndBuyerId(id, user.id())
                .orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }
}