package ro.alexandru.marketplace.repository.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.alexandru.marketplace.entity.Product.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();              //afisam doar produsele valabile
    List<Product> findBySellerId(Long sellerId);//afisam produsele sellerului

    long countByActiveTrue();                      //cate produse sunt la vanzare

    boolean existsByCategoryId(Long categoryId);  // o categorie care are produse nu poate fi stearsa

    // the seller's own products, newest first, hidden ones included;
    // @EntityGraph loads category and seller in the same query
    @EntityGraph(attributePaths = {"category", "seller"})
    List<Product> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    // Public catalog: one page of active products. Each filter is optional (null = don't filter);
    // Pageable adds sorting and pages, @EntityGraph loads category + seller in the same query.
    @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true
              AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:categoryId IS NULL OR p.category.id = :categoryId)
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
            """)
    Page<Product> searchCatalog(@Param("search") String search,
                                @Param("categoryId") Long categoryId,
                                @Param("minPrice") BigDecimal minPrice,
                                @Param("maxPrice") BigDecimal maxPrice,
                                Pageable pageable);

    // one product for the public product page; hidden or missing -> empty
    @EntityGraph(attributePaths = {"category", "seller"})
    Optional<Product> findByIdAndActiveTrue(Long id);

}
