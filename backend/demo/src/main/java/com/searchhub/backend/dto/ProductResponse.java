
package com.searchhub.backend.dto;

public record ProductResponse(
        String id,
        String name,
        String category,
        Integer priceCents
) {
}
