
package com.searchhub.backend;

import com.searchhub.backend.enums.Category;
import com.searchhub.backend.model.Product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/searchhub_test"
})
@AutoConfigureMockMvc
class ProductSearchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        mongoTemplate.dropCollection(Product.class);

        mongoTemplate.insertAll(List.of(
                new Product("FIX-001", "Alpha Drill",
                        "alpha drill", Category.TOOLS.toString(), 1299, true),

                new Product("FIX-002", "Alpha Drill",
                        "alpha drill", Category.TOOLS.toString(), 1499, true),

                new Product("FIX-003", "Alpha Driver",
                        "alpha driver", Category.TOOLS.toString(), 999, true),

                new Product("FIX-004", "Alpha Hidden",
                        "alpha hidden", Category.TOOLS.toString(), 899, false),

                new Product("FIX-005", "A+B Adapter",
                        "a+b adapter", Category.ELECTRONICS.toString(), 599, true),

                new Product("FIX-006", "AB Adapter",
                        "ab adapter", Category.ELECTRONICS.toString(), 699, true),

                new Product("FIX-007", "Alpha Notebook",
                        "alpha notebook", Category.OFFICE.toString(), 499, true)
        ));
    }

    @Test
    void shouldSearchByPrefixAndReturnExactCount() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void shouldFilterByCategory() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void shouldExcludeInactiveProducts() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "hidden"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void shouldSortByNameKeyAndThenId() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[1].id").value("FIX-002"))
                .andExpect(jsonPath("$.items[2].id").value("FIX-003"));
    }

    @Test
    void shouldReturnEmptyItemsForOutOfRangePageButKeepTotal()
            throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "5")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void shouldSearchSpecialCharactersLiterally() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "A+B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-005"));
    }

    @Test
    void shouldNormalizeUppercaseQuery() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "ALPHA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4));
    }

    @Test
    void shouldRejectInvalidCategory() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("category", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidPageAndSize() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());
    }
}
