package com.example.jwtsecurity;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import javax.crypto.spec.SecretKeySpec;

import com.example.jwtsecurity.user.AppUser;
import com.example.jwtsecurity.user.AppUserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JwtAuthenticationTest {

    static final String ISSUER = "https://api.example.com";

    @Autowired
    MockMvc mvc;

    @Autowired
    AppUserRepository users;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtEncoder jwtEncoder;

    @BeforeEach
    void createUsers() {
        users.deleteAll();
        users.save(new AppUser("user", passwordEncoder.encode("password"), "USER"));
        users.save(new AppUser("admin", passwordEncoder.encode("password"), "ADMIN"));
    }

    @Test
    void loginReturnsATokenThatOpensProtectedRoutes() throws Exception {
        callWithToken("/hello", login("user"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, user!"));
    }

    @Test
    void wrongPasswordAndUnknownUserGetTheSame401() throws Exception {
        for (String body : List.of(
                "{\"username\":\"user\",\"password\":\"wrong\"}",
                "{\"username\":\"nobody\",\"password\":\"password\"}")) {
            mvc.perform(post("/auth").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Invalid username or password"));
        }
    }

    @Test
    void blankUsernameIsABadRequest() throws Exception {
        mvc.perform(post("/auth").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"password\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/hello"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Bearer")));
    }

    @Test
    void garbageTokenIs401Not500() throws Exception {
        callWithToken("/hello", "not-a-jwt")
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("invalid_token")));
    }

    @Test
    void tokenSignedWithAnotherKeyIs401() throws Exception {
        JwtEncoder attacker = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec("another-key-that-is-32-bytes-long".getBytes(), "HmacSHA256")).build();
        Instant now = Instant.now();

        callWithToken("/hello", token(attacker, ISSUER, now, now.plusSeconds(900)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFromAnotherIssuerIs401() throws Exception {
        Instant now = Instant.now();

        callWithToken("/hello", token(jwtEncoder, "https://other.example.com", now, now.plusSeconds(900)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rolesDecideBetween403And200() throws Exception {
        callWithToken("/admin/stats", login("user")).andExpect(status().isForbidden());
        callWithToken("/admin/stats", login("admin")).andExpect(status().isOk());
    }

    @Test
    void expiredTokenIsAcceptedForTheFirst60Seconds() throws Exception {
        Instant now = Instant.now();

        callWithToken("/hello", token(jwtEncoder, ISSUER, now.minusSeconds(900), now.minusSeconds(30)))
                .andExpect(status().isOk());
        callWithToken("/hello", token(jwtEncoder, ISSUER, now.minusSeconds(900), now.minusSeconds(90)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void badTokenBreaksEvenThePublicLoginRoute() throws Exception {
        mvc.perform(post("/auth")
                        .header("Authorization", "Bearer expired-or-broken")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user\",\"password\":\"password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletingTheUserDoesNotKillTheirToken() throws Exception {
        String token = login("user");
        users.deleteAll();

        callWithToken("/hello", token).andExpect(status().isOk());
    }

    private String login(String username) throws Exception {
        String json = mvc.perform(post("/auth").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    private ResultActions callWithToken(String path, String token) throws Exception {
        return mvc.perform(get(path).header("Authorization", "Bearer " + token));
    }

    private static String token(JwtEncoder encoder, String issuer, Instant issuedAt, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer).subject("user").issuedAt(issuedAt).expiresAt(expiresAt)
                .claim("roles", List.of("ROLE_USER"))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
