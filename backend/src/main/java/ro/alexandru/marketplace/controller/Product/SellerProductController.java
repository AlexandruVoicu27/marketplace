package ro.alexandru.marketplace.controller.Product;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Products.ProductRequest;
import ro.alexandru.marketplace.dto.Products.ProductResponse;
import ro.alexandru.marketplace.service.Product.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/seller/products")     // SELLER only (see SecurityConfig)
@RequiredArgsConstructor
public class SellerProductController {

    private final ProductService productService;

    //produsele mele (si cele ascunse)
    @GetMapping
    public List<ProductResponse> getMyProducts() {
        return productService.getMyProducts();
    }

    //un produs de-al meu
    @GetMapping("/{id}")
    public ProductResponse getMyProduct(@PathVariable Long id) {
        return productService.getMyProduct(id);
    }

    //adauga produs
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    //modifica produsul
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    //ascunde produsul (active = false)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    //il pune inapoi la vanzare
    @PutMapping("/{id}/restore")
    public ProductResponse restore(@PathVariable Long id) {
        return productService.restore(id);
    }
}