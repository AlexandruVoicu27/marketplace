package ro.alexandru.marketplace.repository.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.alexandru.marketplace.entity.Order.OrderItem;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // everything a seller sold between two moments, without canceled orders;

    @Query("""
            SELECT i FROM OrderItem i
            JOIN FETCH i.order o
            JOIN FETCH i.product p
            WHERE p.seller.id = :sellerId
              AND o.status <> ro.alexandru.marketplace.entity.Order.OrderStatus.CANCELED
              AND o.createdAt >= :from
              AND o.createdAt < :to
            """)
    List<OrderItem> findSellerSales(@Param("sellerId") Long sellerId,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to);

    // everything ALL sellers sold between two moments, without canceled orders (admin's dashboard)
    @Query("""
            SELECT i FROM OrderItem i
            JOIN FETCH i.order o
            JOIN FETCH i.product p
            JOIN FETCH p.seller
            WHERE o.status <> ro.alexandru.marketplace.entity.Order.OrderStatus.CANCELED
              AND o.createdAt >= :from
              AND o.createdAt < :to
            """)
    List<OrderItem> findAllSales(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    // every sale of one product, without canceled orders
    @Query("""
            SELECT i FROM OrderItem i
            JOIN FETCH i.order o
            WHERE i.product.id = :productId
              AND o.status <> ro.alexandru.marketplace.entity.Order.OrderStatus.CANCELED
            """)
    List<OrderItem> findProductSales(@Param("productId") Long productId);
}