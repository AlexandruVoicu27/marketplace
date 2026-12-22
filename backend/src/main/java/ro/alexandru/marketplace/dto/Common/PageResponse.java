package ro.alexandru.marketplace.dto.Common;

import org.springframework.data.domain.Page;

import java.util.List;

// one page of results + what the frontend needs to draw the page buttons
public record PageResponse<T>(
        List<T> content,        // the items on this page
        int page,               // current page, starting at 0
        int size,               // items per page
        long totalElements,     // how many items match the filters, on all pages
        int totalPages,
        boolean first,
        boolean last
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}