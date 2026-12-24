package ro.alexandru.marketplace.repository.Order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Order.Order;
import ro.alexandru.marketplace.entity.Order.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    Optional<Order> findByIdAndBuyerId(Long id, Long buyerId);

    // for the admin: pages of orders. The items are not in @EntityGraph on purpose: a page plus a list
    // would make Hibernate read ALL the orders (they come in groups, see default_batch_fetch_size)
    @EntityGraph(attributePaths = "buyer")
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "buyer")
    Page<Order> findAll(Pageable pageable);

    long countByStatus(OrderStatus status);
}
