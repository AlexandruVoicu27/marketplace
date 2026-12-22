package ro.alexandru.marketplace.repository.Order;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Order.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    Optional<Order> findByIdAndBuyerId(Long id, Long buyerId);
}
