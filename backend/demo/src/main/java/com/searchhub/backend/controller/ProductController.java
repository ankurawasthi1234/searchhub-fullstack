
package com.searchhub.backend.controller;

import com.searchhub.backend.dto.SearchResponse;
import com.searchhub.backend.service.ProductService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/search")
    public SearchResponse searchProducts(

            @RequestParam(defaultValue = "") String q,

            @RequestParam(required = false)
            String category,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        return productService.search(
                q,
                category,
                page,
                size
        );
    }
}
