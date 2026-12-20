package ro.alexandru.marketplace.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.dto.Categories.CategoryRequest;
import ro.alexandru.marketplace.dto.Categories.CategoryResponse;
import ro.alexandru.marketplace.entity.Category;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.CategoryRepository;
import ro.alexandru.marketplace.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)     //anything that it s done to the database is counted as 1
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id)
    {
        return CategoryResponse.from(findOrThrow(id));
    }
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new BadRequestException("Category '" + request.name() + "' already exists");
        }

        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findOrThrow(id);

        boolean nameChanged = !category.getName().equals(request.name());
        if (nameChanged && categoryRepository.existsByName(request.name())) {
            throw new BadRequestException("Category '" + request.name() + "' already exists");
        }

        category.setName(request.name());
        category.setDescription(request.description());

        return CategoryResponse.from(category);   // no save() needed, see below
    }

    @Transactional
    public void delete(Long id) {
        Category category = findOrThrow(id);

        if (productRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Category has products and cannot be deleted");
        }

        categoryRepository.delete(category);
    }

    private Category findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }
}