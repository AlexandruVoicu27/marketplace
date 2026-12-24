package ro.alexandru.marketplace.entity.Order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import ro.alexandru.marketplace.entity.User.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")     // "order" is reserved in MySQL; without this it fails
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version //so that an order can't be shipped and canceled at the same moment
    private long version;

    @Column(nullable = false)
    private String shippingAddress;      // the whole address in one text, to show it

    @Embedded
    private DeliveryAddress deliveryAddress;      // the same address, each part in its own column

    // varchar, so that a new payment method can be added later without changing the column
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(30)")
    private PaymentMethod paymentMethod;      // null for the orders placed before it existed

    @Column(nullable = false, precision = 10, scale = 2)  // max 99999999.99
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PLACED;     // every new order starts as PLACED

    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // many orders -> one buyer
    @JoinColumn(name = "buyer_id")
    private User buyer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();      // one order -> many items
}
