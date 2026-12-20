package ro.alexandru.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();              //afisam doar produsele valabile
    List<Product> findBySellerId(Long sellerId);//afisam produsele sellerului

    boolean existsByCategoryId(Long categoryId);  // o categorie care are produse nu poate fi stearsa;

}
