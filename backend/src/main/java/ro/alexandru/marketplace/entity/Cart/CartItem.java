package ro.alexandru.marketplace.entity.Cart;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ro.alexandru.marketplace.entity.Product.Product;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "product_id"}))
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // many items -> one cart
    @JoinColumn(name = "cart_id")
    private Cart cart;                                       // name must match mappedBy = "cart"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // which product is in the cart
    @JoinColumn(name = "product_id")
    private Product product;
}
