
package com.searchhub.backend.service;

import com.searchhub.backend.dto.ProductResponse;
import com.searchhub.backend.dto.SearchResponse;
import com.searchhub.backend.enums.Category;
import com.searchhub.backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public SearchResponse search(
            String q,
            String category,
            int page,
            int size
    ) {

        // Validate page
        if (page < 0 || page > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be between 0 and 1000"
            );
        }

        // Validate size
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Size must be between 1 and 100"
            );
        }

        // Normalize search keyword
        String normalizedQuery = q == null
                ? ""
                : q.trim().toLowerCase(Locale.ROOT);

        // Validate search length
        if (normalizedQuery.length() > 80) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search query cannot exceed 80 characters"
            );
        }

        // Validate category
        String normalizedCategory = null;

        if (category != null && !category.trim().isEmpty()) {

            String categoryValue = category.trim();

            try {
                normalizedCategory = Category.valueOf(
                        categoryValue
                ).name();

            } catch (IllegalArgumentException exception) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid category"
                );
            }
        }

        // Fetch paginated products
        List<ProductResponse> items =
                productRepository.search(
                        normalizedQuery,
                        normalizedCategory,
                        page,
                        size
                );

        // Get total matching products
        long total = productRepository.count(
                normalizedQuery,
                normalizedCategory
        );

        // Calculate total pages
        int totalPages = (int) Math.ceil(
                (double) total / size
        );

        return new SearchResponse(
                items,
                page,
                size,
                total,
                totalPages
        );
    }
}
