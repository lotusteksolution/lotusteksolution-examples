package com.lotustek.orders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.security.oauth2.resourceserver.jwt.issuer-uri=",
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9090/certs"
})
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderRepository orders;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private Order anaOrder;
    private Order benOrder;

    @BeforeEach
    void seed() {
        orders.deleteAll();
        anaOrder = orders.save(new Order("ana-sub", "Mechanical Keyboard", new BigDecimal("129.00")));
        benOrder = orders.save(new Order("ben-sub", "USB-C Dock", new BigDecimal("89.50")));

        when(jwtDecoder.decode("ana-token")).thenReturn(token("ana-token", "ana-sub", List.of("USER")));
        when(jwtDecoder.decode("admin-token")).thenReturn(token("admin-token", "admin-sub", List.of("ADMIN")));
    }

    private static Jwt token(String value, String subject, List<String> roles) {
        return Jwt.withTokenValue(value)
            .header("alg", "RS256")
            .subject(subject)
            .claim("roles", roles)
            .issuedAt(Instant.now().minusSeconds(10))
            .expiresAt(Instant.now().plusSeconds(300))
            .build();
    }

    @Test
    void rejectsRequestsWithoutJwt() throws Exception {
        mvc.perform(get("/orders/{id}", anaOrder.getId()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerCanReadHerOwnOrder() throws Exception {
        mvc.perform(get("/orders/{id}", anaOrder.getId())
                .header("Authorization", "Bearer ana-token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.product").value("Mechanical Keyboard"))
            .andExpect(jsonPath("$.ownerId").doesNotExist());
    }

    @Test
    void otherUserGets404Not403WhenProbingAnotherOrder() throws Exception {
        mvc.perform(get("/orders/{id}", benOrder.getId())
                .header("Authorization", "Bearer ana-token"))
            .andExpect(status().isNotFound());
    }

    @Test
    void nonAdminCannotReadAllOrders() throws Exception {
        mvc.perform(get("/orders/all")
                .header("Authorization", "Bearer ana-token"))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminRoleClaimGrantsAccessToAllOrders() throws Exception {
        mvc.perform(get("/orders/all")
                .header("Authorization", "Bearer admin-token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void creatingOrderAttachesJwtSubjectAsOwner() throws Exception {
        mvc.perform(post("/orders")
                .header("Authorization", "Bearer ana-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"product": "Laptop Stand", "total": 45.00}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.product").value("Laptop Stand"));

        mvc.perform(get("/orders")
                .header("Authorization", "Bearer ana-token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }
}
