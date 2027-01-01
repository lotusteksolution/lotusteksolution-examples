package com.example.broken;

import com.example.orders.OrderApiController;
import com.example.orders.OrderPageController;
import com.example.orders.OrderService;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Proves each bug from the article: same controllers, but with a broken set of advices. */
class BrokenAdviceTest {

    @Test
    void unscopedAdviceSendsJsonToABrowser() throws Exception {
        try (var context = appWithAdvicesFrom("com.example.broken.unscoped")) {
            mvc(context).perform(get("/orders/999").accept(MediaType.TEXT_HTML, MediaType.ALL))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }
    }

    @Test
    void unorderedCatchAllTurnsThe404IntoA500() throws Exception {
        try (var context = appWithAdvicesFrom("com.example.broken.unordered")) {
            mvc(context).perform(get("/api/orders/999"))
                    .andExpect(status().isInternalServerError());
        }
    }

    @Test
    void controllerSelectorAlsoCatchesRestControllers() throws Exception {
        try (var context = appWithAdvicesFrom("com.example.broken.overlap")) {
            mvc(context).perform(get("/api/orders/999").accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
        }
    }

    @Test
    void catchAllInTheSameClassHidesAWrappedException() throws Exception {
        try (var context = appWithAdvicesFrom("com.example.broken.wrapped")) {
            mvc(context).perform(get("/api/orders/999")).andExpect(status().isNotFound());
            mvc(context).perform(get("/api/wrapped")).andExpect(status().isInternalServerError());
        }
        // Without the catch-all, Spring finds the handler by looking at the cause.
        try (var context = appWithAdvicesFrom("com.example.broken.overlap")) {
            mvc(context).perform(get("/api/wrapped")).andExpect(status().isNotFound());
        }
    }

    private static AnnotationConfigWebApplicationContext appWithAdvicesFrom(String packageName) {
        var context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.register(App.class);
        context.scan(packageName);
        context.refresh();
        return context;
    }

    private static MockMvc mvc(AnnotationConfigWebApplicationContext context) {
        return MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Configuration
    @EnableAutoConfiguration
    @Import({OrderService.class, OrderApiController.class, OrderPageController.class, WrappingController.class})
    static class App {
    }
}
