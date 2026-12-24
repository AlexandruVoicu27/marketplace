package ro.alexandru.marketplace.entity.Order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ro.alexandru.marketplace.entity.Product.Product;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;   // price at the moment of purchase, so later price changes don't affect old orders

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // many items -> one order
    @JoinColumn(name = "order_id")
    private Order order;                                     // name must match mappedBy = "order"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // which product was bought
    @JoinColumn(name = "product_id")
    private Product product;
}
