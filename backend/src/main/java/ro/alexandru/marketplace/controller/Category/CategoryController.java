package ro.alexandru.marketplace.controller.Category;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Categories.CategoryRequest;
import ro.alexandru.marketplace.dto.Categories.CategoryResponse;
import ro.alexandru.marketplace.service.Category.CategoryService;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    //afiseaza toate categoriile
    @GetMapping("/api/categories")
    public List<CategoryResponse> getAll() {
        return categoryService.getAll();
    }

    //afiseaza o categorie dupa id
    @GetMapping("/api/categories/{id}")
    public CategoryResponse getById(@PathVariable Long id) {
        return categoryService.getById(id);
    }

    //creeaza categorii
    @PostMapping("/api/admin/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        return categoryService.create(request);
    }

    //updateaza categoria dupa id
    @PutMapping("/api/admin/categories/{id}")
    public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    //sterge categoria dupa id
    @DeleteMapping("/api/admin/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}