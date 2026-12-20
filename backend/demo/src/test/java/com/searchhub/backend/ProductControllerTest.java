package com.searchhub.backend;

import com.searchhub.backend.controller.ProductController;
import com.searchhub.backend.dto.SearchResponse;
import com.searchhub.backend.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {

    private MockMvc mockMvc;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = mock(ProductService.class);

        ProductController controller =
                new ProductController(productService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void shouldReturn200ForSearchRequest() throws Exception {
        when(productService.search("alpha", null, 0, 20))
                .thenReturn(new SearchResponse(
                        List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.total").value(0));

        verify(productService).search("alpha", null, 0, 20);
    }

    @Test
    void shouldUseDefaultParameters() throws Exception {
        when(productService.search("", null, 0, 20))
                .thenReturn(new SearchResponse(
                        List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk());

        verify(productService).search("", null, 0, 20);
    }

    @Test
    void shouldPassAllSearchParameters() throws Exception {
        when(productService.search("alpha", "TOOLS", 1, 10))
                .thenReturn(new SearchResponse(
                        List.of(), 1, 10, 0, 0));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(productService).search("alpha", "TOOLS", 1, 10);
    }

    @Test
    void shouldReturn400ForNonNumericPage() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("page", "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void shouldReturn400ForNonNumericSize() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("size", "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }
}
