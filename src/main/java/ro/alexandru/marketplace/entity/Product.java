package ro.alexandru.marketplace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id  //primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) //genereaza databaseul id ul
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)  // max 99999999.99
    private BigDecimal price;

    private int stock;
    private String imageUrl;
    private boolean active = true;   // soft delete: false = hidden, but old orders still point to it

    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   //mai multe produse pot avea o categorie
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   //un seller poate avea mai multe produse
    @JoinColumn(name = "seller_id")
    private User seller;
}
