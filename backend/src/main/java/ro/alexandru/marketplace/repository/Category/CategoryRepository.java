package ro.alexandru.marketplace.repository.Category;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Category.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);   // same name, but on ANOTHER category
}
