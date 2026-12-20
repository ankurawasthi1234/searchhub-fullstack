
package com.searchhub.backend.config;

import com.searchhub.backend.model.Product;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(MongoTemplate mongoTemplate) {

        return args -> {

            // Create indexes
            mongoTemplate.indexOps(Product.class)
                    .ensureIndex(
                            new Index()
                                    .on("active", Sort.Direction.ASC)
                                    .on("nameKey", Sort.Direction.ASC)
                                    .on("_id", Sort.Direction.ASC)
                    );

            mongoTemplate.indexOps(Product.class)
                    .ensureIndex(
                            new Index()
                                    .on("active", Sort.Direction.ASC)
                                    .on("category", Sort.Direction.ASC)
                                    .on("nameKey", Sort.Direction.ASC)
                                    .on("_id", Sort.Direction.ASC)
                    );

            // Avoid duplicate seed data
            if (mongoTemplate.count(
                    new org.springframework.data.mongodb.core.query.Query(),
                    Product.class) > 0) {
               // mongoTemplate.dropCollection(Product.class); // Just for check

                System.out.println("Products already seeded.");
                return;
            }

            List<Product> products = new ArrayList<>();

            // Seven explicit fixtures
            products.add(new Product(
                    "FIX-001", "Alpha Drill",
                    "alpha drill", "TOOLS", 10000, true
            ));

            products.add(new Product(
                    "FIX-002", "Alpha Drill",
                    "alpha drill", "TOOLS", 12000, true
            ));

            products.add(new Product(
                    "FIX-003", "Alpha Driver",
                    "alpha driver", "TOOLS", 15000, true
            ));

            products.add(new Product(
                    "FIX-004", "Alpha Hidden",
                    "alpha hidden", "TOOLS", 20000, false
            ));

            products.add(new Product(
                    "FIX-005", "A+B Adapter",
                    "a+b adapter", "ELECTRONICS", 5000, true
            ));

            products.add(new Product(
                    "FIX-006", "AB Adapter",
                    "ab adapter", "ELECTRONICS", 6000, true
            ));

            products.add(new Product(
                    "FIX-007", "Alpha Notebook",
                    "alpha notebook", "OFFICE", 3000, true
            ));

            // Generate 50,000 deterministic products
            String[] categories = {
                    "TOOLS", "OFFICE", "ELECTRONICS"
            };

            for (int i = 1; i <= 50000; i++) {

                String name = String.format(
                        Locale.ROOT,
                        "Item %05d",
                        i
                );

                String id = String.format(
                        Locale.ROOT,
                        "ITEM-%05d",
                        i
                );

                String category = categories[
                        (i - 1) % categories.length
                ];

                products.add(new Product(
                        id,
                        name,
                        name.toLowerCase(Locale.ROOT),
                        category,
                        1000 + (i % 100000),
                        true
                ));
            }

            // Bulk insert
            mongoTemplate.bulkOps(
                    BulkOperations.BulkMode.UNORDERED,
                    Product.class
            ).insert(products).execute();

            System.out.println(
                    "Seed completed: " + products.size() +
                    " products inserted."
            );
        };
    }
}
