package com.example.shipping;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.ManagementFactory;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class QuoteResourceTest {

    @Test
    void createsTheCalculatorNamedInTheFile() {
        given().queryParam("kg", 4)
                .when().get("/quotes/express")
                .then().statusCode(200)
                .body("carrier", is("express"))
                .body("price", is(14.0f));
    }

    @Test
    void returns404ForAnUnknownCarrier() {
        when().get("/quotes/pigeon").then().statusCode(404);
    }

    @Test
    void startTimeBelongsToThisRunNotToTheBuild() {
        String startedAt = when().get("/instance").then().statusCode(200)
                .extract().path("startedAt");

        Instant testRunStarted = Instant.ofEpochMilli(ManagementFactory.getRuntimeMXBean().getStartTime());
        assertTrue(Instant.parse(startedAt).isAfter(testRunStarted));
    }
}
