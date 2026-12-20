
package com.searchhub.backend.repository;

import com.searchhub.backend.dto.ProductResponse;
import com.searchhub.backend.model.Product;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.regex.Pattern;

@Repository
public class ProductRepository {

    private final MongoTemplate mongoTemplate;

    public ProductRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<ProductResponse> search(
            String q,
            String category,
            int page,
            int size
    ) {

        Query query = buildQuery(q, category);

        query.with(Sort.by(
                Sort.Order.asc("nameKey"),
                Sort.Order.asc("_id")
        ));

        query.skip((long) page * size);
        query.limit(size);

        return mongoTemplate.find(query, Product.class)
                .stream()
                .map(product -> new ProductResponse(
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        product.getPriceCents()
                ))
                .toList();
    }

    public long count(String q, String category) {

        Query query = buildQuery(q, category);

        return mongoTemplate.count(query, Product.class);
    }

    private Query buildQuery(String q, String category) {

        Query query = new Query();

        // Only active products
        query.addCriteria(
                Criteria.where("active").is(true)
        );

        // Prefix search
        if (q != null && !q.isBlank()) {

            String normalized = q.trim().toLowerCase(
                    java.util.Locale.ROOT
            );

            String escaped = Pattern.quote(normalized);

            query.addCriteria(
                    Criteria.where("nameKey")
                            .regex("^" + escaped)
            );
        }

        // Category filter
        if (category != null && !category.isBlank()) {

            query.addCriteria(
                    Criteria.where("category").is(category)
            );
        }

        return query;
    }
}
