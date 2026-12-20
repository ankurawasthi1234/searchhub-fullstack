
package com.searchhub.backend.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;

    private String nameKey;

    private String category;

    private Integer priceCents;

    private boolean active;
}