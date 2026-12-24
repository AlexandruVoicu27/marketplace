package ro.alexandru.marketplace.controller.Product;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.alexandru.marketplace.dto.Common.PageResponse;
import ro.alexandru.marketplace.dto.Products.ProductResponse;
import ro.alexandru.marketplace.service.Product.CatalogService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")     // open to everyone, guests too (GET only, see SecurityConfig)
@RequiredArgsConstructor
public class ProductController {

    private final CatalogService catalogService;

    //catalogul: cautare, filtre, sortare, pagini
    // e.g. /api/products?search=casti&categoryId=1&minPrice=50&maxPrice=300&sort=price_asc&page=0&size=12
    @GetMapping
    public PageResponse<ProductResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return catalogService.search(search, categoryId, minPrice, maxPrice, sort, page, size);
    }

    //pagina unui produs
    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return catalogService.getById(id);
    }
}