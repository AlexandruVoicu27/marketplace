package ro.alexandru.marketplace.service.Product;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.dto.Common.PageResponse;
import ro.alexandru.marketplace.dto.Products.ProductResponse;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;
import ro.alexandru.marketplace.repository.Product.ProductRepository;

import java.math.BigDecimal;

// what buyers and guests see: only active products
@Service
@RequiredArgsConstructor
public class CatalogService {

    private static final int MAX_PAGE_SIZE = 50;   // nobody can ask for 1 000 000 products at once

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, Long categoryId,
                                                BigDecimal minPrice, BigDecimal maxPrice,
                                                String sort, int page, int size) {
        if (page < 0) {
            throw new BadRequestException("page cannot be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("minPrice cannot be greater than maxPrice");
        }

        // "   " or "" means no search
        String text = (search == null || search.isBlank()) ? null : search.trim();

        Pageable pageable = PageRequest.of(page, size, toSort(sort));

        return PageResponse.from(
                productRepository.searchCatalog(text, categoryId, minPrice, maxPrice, pageable)
                        .map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    // only these sort options exist; anything else is a 400
    // (never pass the user's text straight to Sort: they could sort by any field)
    private Sort toSort(String sort) {
        Sort newestFirst = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
        if (sort == null || sort.isBlank()) {
            return newestFirst;
        }
        return switch (sort) {
            case "newest" -> newestFirst;
            case "price_asc" -> Sort.by(Sort.Order.asc("price"), Sort.Order.desc("id"));
            case "price_desc" -> Sort.by(Sort.Order.desc("price"), Sort.Order.desc("id"));
            case "name_asc" -> Sort.by(Sort.Order.asc("name"), Sort.Order.desc("id"));
            default -> throw new BadRequestException(
                    "sort must be one of: newest, price_asc, price_desc, name_asc");
        };
    }
}