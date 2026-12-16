package com.lotusteksolution.orders.after;

import com.lotusteksolution.orders.StockLevel;
import com.lotusteksolution.orders.StockNotFoundException;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(InventoryClient.class)
@Import(HttpConfig.class)
class InventoryClientTest {

    private static final String BASE = "https://inventory.example.com";

    @Autowired
    InventoryClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    void readsStockAndSendsTheCustomizerHeader() {
        server.expect(requestTo(BASE + "/stock/KB-42"))
                .andExpect(header("X-Client-Name", "orders-service"))
                .andRespond(withSuccess("""
                        {"sku":"KB-42","quantity":7}""", MediaType.APPLICATION_JSON));

        assertThat(client.getStock("KB-42")).isEqualTo(new StockLevel("KB-42", 7));
    }

    @Test
    void listsStock() {
        server.expect(requestTo(BASE + "/stock?warehouse=east"))
                .andRespond(withSuccess("""
                        [{"sku":"KB-42","quantity":7}]""", MediaType.APPLICATION_JSON));

        assertThat(client.listStock("east")).containsExactly(new StockLevel("KB-42", 7));
    }

    @Test
    void reservesAndCancels() {
        server.expect(requestTo(BASE + "/reservations"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {"sku":"KB-42","quantity":2}"""))
                .andRespond(withSuccess("""
                        {"id":"r-1","sku":"KB-42","quantity":2}""", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/reservations/r-1"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withNoContent());

        client.cancel(client.reserve("KB-42", 2).id());

        server.verify();
    }

    @Test
    void mapsNotFoundToADomainException() {
        server.expect(requestTo(BASE + "/stock/NOPE")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatExceptionOfType(StockNotFoundException.class)
                .isThrownBy(() -> client.getStock("NOPE"));
    }

    @Test
    void otherErrorsKeepTheirSpringExceptions() {
        server.expect(requestTo(BASE + "/stock/KB-42")).andRespond(withServerError());

        assertThatExceptionOfType(HttpServerErrorException.class)
                .isThrownBy(() -> client.getStock("KB-42"));
    }
}
