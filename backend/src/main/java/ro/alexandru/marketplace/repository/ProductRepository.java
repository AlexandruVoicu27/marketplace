package ro.alexandru.marketplace.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();              //afisam doar produsele valabile
    List<Product> findBySellerId(Long sellerId);//afisam produsele sellerului

    boolean existsByCategoryId(Long categoryId);  // o categorie care are produse nu poate fi stearsa

    // the seller's own products, newest first, hidden ones included;
    // @EntityGraph loads category and seller in the same query
    @EntityGraph(attributePaths = {"category", "seller"})
    List<Product> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
}
