package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class ShopApplicationTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    PointsService points;

    @Test
    void startsWithoutACycleAndAwardsPoints() {
        assertThat(mvc.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"customer\":\"ann\",\"price\":120}"))
                .hasStatus(201)
                .bodyJson().extractingPath("$.total").isEqualTo(120);

        assertThat(points.pointsOf("ann")).isEqualTo(120);
    }
}
