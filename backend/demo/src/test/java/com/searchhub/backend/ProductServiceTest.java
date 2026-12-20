package com.searchhub.backend;

import com.searchhub.backend.dto.SearchResponse;
import com.searchhub.backend.repository.ProductRepository;
import com.searchhub.backend.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldNormalizeSearchQuery() {
        when(productRepository.search("alpha", null, 0, 20))
                .thenReturn(List.of());
        when(productRepository.count("alpha", null))
                .thenReturn(5L);

        SearchResponse response =
                productService.search("  ALPHA  ", null, 0, 20);

        assertEquals(5L, response.total());
        assertEquals(1, response.totalPages());

        verify(productRepository).search("alpha", null, 0, 20);
        verify(productRepository).count("alpha", null);
    }

    @Test
    void shouldTreatNullAndBlankQueryAsEmpty() {
        when(productRepository.search("", null, 0, 20))
                .thenReturn(List.of());
        when(productRepository.count("", null))
                .thenReturn(0L);

        SearchResponse response =
                productService.search("   ", null, 0, 20);

        assertEquals(0L, response.total());
        assertEquals(0, response.totalPages());

        verify(productRepository).search("", null, 0, 20);
    }

    @Test
    void shouldTrimCategory() {
        when(productRepository.search("", "TOOLS", 0, 20))
                .thenReturn(List.of());
        when(productRepository.count("", "TOOLS"))
                .thenReturn(2L);

        productService.search("", " TOOLS ", 0, 20);

        verify(productRepository).search("", "TOOLS", 0, 20);
        verify(productRepository).count("", "TOOLS");
    }

    @Test
    void shouldCalculateTotalPages() {
        when(productRepository.search("alpha", null, 0, 2))
                .thenReturn(List.of());
        when(productRepository.count("alpha", null))
                .thenReturn(5L);

        SearchResponse response =
                productService.search("alpha", null, 0, 2);

        assertEquals(5L, response.total());
        assertEquals(3, response.totalPages());
        assertEquals(0, response.page());
        assertEquals(2, response.size());
    }

    @Test
    void shouldReturnZeroTotalPagesWhenNoResults() {
        when(productRepository.search("", null, 0, 20))
                .thenReturn(List.of());
        when(productRepository.count("", null))
                .thenReturn(0L);

        SearchResponse response =
                productService.search("", null, 0, 20);

        assertEquals(0L, response.total());
        assertEquals(0, response.totalPages());
    }

    @Test
    void shouldRejectQueryLongerThan80Characters() {
        String query = "a".repeat(81);

        assertThrows(ResponseStatusException.class,
                () -> productService.search(query, null, 0, 20));

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldRejectNegativePage() {
        assertThrows(ResponseStatusException.class,
                () -> productService.search("", null, -1, 20));

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldRejectPageGreaterThan1000() {
        assertThrows(ResponseStatusException.class,
                () -> productService.search("", null, 1001, 20));

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldRejectInvalidSize() {
        assertThrows(ResponseStatusException.class,
                () -> productService.search("", null, 0, 0));

        assertThrows(ResponseStatusException.class,
                () -> productService.search("", null, 0, 101));

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldRejectInvalidCategory() {
        assertThrows(ResponseStatusException.class,
                () -> productService.search("", "INVALID", 0, 20));

        verifyNoInteractions(productRepository);
    }
}
