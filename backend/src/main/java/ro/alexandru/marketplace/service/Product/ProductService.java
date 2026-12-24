package ro.alexandru.marketplace.service.Product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.cache.CachedUser;
import ro.alexandru.marketplace.dto.Products.ProductRequest;
import ro.alexandru.marketplace.dto.Products.ProductResponse;
import ro.alexandru.marketplace.entity.Category.Category;
import ro.alexandru.marketplace.entity.Product.Product;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.ForbiddenException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.Category.CategoryRepository;
import ro.alexandru.marketplace.repository.Product.ProductRepository;
import ro.alexandru.marketplace.repository.User.UserRepository;
import ro.alexandru.marketplace.service.Auth.CurrentUserService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    // all products of the logged-in seller, hidden ones too
    @Transactional(readOnly = true)
    public List<ProductResponse> getMyProducts() {
        CachedUser seller = currentUserService.get();
        return productRepository.findBySellerIdOrderByCreatedAtDesc(seller.id()).stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getMyProduct(Long id) {
        return ProductResponse.from(findMyProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        CachedUser seller = currentUserService.get();

        Product product = new Product();
        // getReferenceById: no query, just "the user with this id" for the seller_id column
        product.setSeller(userRepository.getReferenceById(seller.id()));   // the logged-in user, never from the JSON
        applyRequest(product, request);

        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findMyProduct(id);
        applyRequest(product, request);
        return ProductResponse.from(product);   // no save() needed: the transaction saves the change
    }

    // soft delete: hidden from the shop, but old orders still point to it
    @Transactional
    public void delete(Long id) {
        Product product = findMyProduct(id);
        product.setActive(false);
    }

    // puts a hidden product back on sale
    @Transactional
    public ProductResponse restore(Long id) {
        Product product = findMyProduct(id);
        product.setActive(true);
        return ProductResponse.from(product);
    }

    // the product must exist (404) and belong to the logged-in seller (403)
    private Product findMyProduct(Long id) {
        CachedUser seller = currentUserService.get();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));

        if (!product.getSeller().getId().equals(seller.id())) {
            throw new ForbiddenException("This product belongs to another seller");
        }
        return product;
    }

    // copies the fields from the JSON into the entity (used by create and update)
    private void applyRequest(Product product, ProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BadRequestException("Category " + request.categoryId() + " does not exist"));

        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setImageUrl(request.imageUrl());
        product.setCategory(category);
    }
}