package ro.alexandru.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);
}
