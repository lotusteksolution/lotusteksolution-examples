package com.example.paging;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

// Runs against the 50 products created by DataInitializer
@SpringBootTest
@AutoConfigureMockMvc
class ProductApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void returnsAPageWithStableJson() throws Exception {
        mvc.perform(get("/api/products?page=1&size=3&sort=price,desc"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(19, 24, 29)))
                .andExpect(jsonPath("$.page.size").value(3))
                .andExpect(jsonPath("$.page.number").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(50))
                .andExpect(jsonPath("$.page.totalPages").value(17));
    }

    @Test
    void filtersAndSortsByTwoFields() throws Exception {
        mvc.perform(get("/api/products?category=books&size=3&sort=price,asc&sort=name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", contains("Product 50", "Product 40", "Product 30")))
                .andExpect(jsonPath("$.page.totalElements").value(25));
    }

    @Test
    void capsTheSizeAndIgnoresANegativePage() throws Exception {
        mvc.perform(get("/api/products?size=100000&page=-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size").value(100))
                .andExpect(jsonPath("$.page.number").value(0));
    }

    @Test
    void rejectsASortFieldThatIsNotAllowed() throws Exception {
        mvc.perform(get("/api/products?sort=nope,asc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?sort=category,asc")).andExpect(status().isBadRequest());
    }

    @Test
    void namesSortAsTextNotAsNumbers() throws Exception {
        mvc.perform(get("/api/products?size=3&sort=name,desc"))
                .andExpect(jsonPath("$.content[*].name", contains("Product 9", "Product 8", "Product 7")));
    }

    @Test
    void sliceKnowsOnlyIfThereIsANextPage() throws Exception {
        mvc.perform(get("/api/products/slice?page=4&size=10"))
                .andExpect(jsonPath("$.items", hasSize(10)))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void scrollContinuesFromTheCursor() throws Exception {
        mvc.perform(get("/api/products/scroll"))
                .andDo(print())
                .andExpect(jsonPath("$.items[*].id", contains(49, 44, 39, 34, 29, 24, 19, 14, 9, 4)))
                .andExpect(jsonPath("$.next.afterPrice").value(14.0))
                .andExpect(jsonPath("$.next.afterId").value(4));

        mvc.perform(get("/api/products/scroll?afterPrice=14.00&afterId=4"))
                .andExpect(jsonPath("$.items[0].id").value(48));

        mvc.perform(get("/api/products/scroll?afterPrice=11.00&afterId=1"))
                .andExpect(jsonPath("$.items", hasSize(10)))
                .andExpect(jsonPath("$.next").isEmpty());
    }
}
