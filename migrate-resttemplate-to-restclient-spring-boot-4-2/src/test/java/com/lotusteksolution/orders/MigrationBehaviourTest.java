package com.lotusteksolution.orders;

import java.time.Duration;

import com.lotusteksolution.orders.before.InventoryErrorHandler;

import org.junit.jupiter.api.Test;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MigrationBehaviourTest {

    @Test
    void aRestClientCanBorrowTheSetupOfAnExistingRestTemplate() {
        RestTemplate restTemplate = new RestTemplateBuilder()
                .rootUri("https://inventory.example.com")
                .additionalInterceptors(new ClientNameInterceptor())
                .errorHandler(new InventoryErrorHandler())
                .build();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(requestTo("https://inventory.example.com/stock/KB-42"))
                .andExpect(header("X-Client-Name", "orders-service"))
                .andRespond(withSuccess("""
                        {"sku":"KB-42","quantity":7}""", MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://inventory.example.com/stock/NOPE"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        RestClient restClient = RestClient.create(restTemplate);

        assertThat(restClient.get().uri("/stock/{sku}", "KB-42").retrieve().body(StockLevel.class))
                .isEqualTo(new StockLevel("KB-42", 7));
        assertThatExceptionOfType(StockNotFoundException.class).isThrownBy(() ->
                restClient.get().uri("/stock/{sku}", "NOPE").retrieve().body(StockLevel.class));
    }

    @Test
    void aPlainRestTemplateUsesADifferentHttpClientThanABuiltOne() {
        assertThat(new RestTemplate().getRequestFactory())
                .isInstanceOf(SimpleClientHttpRequestFactory.class);
        assertThat(new RestTemplateBuilder().build().getRequestFactory())
                .isInstanceOf(JdkClientHttpRequestFactory.class);
    }

    @Test
    void retrieveAloneSendsNothing() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://inventory.example.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://inventory.example.com/reservations/r-1"))
                .andRespond(withNoContent());
        RestClient restClient = builder.build();

        restClient.delete().uri("/reservations/{id}", "r-1").retrieve();
        assertThatExceptionOfType(AssertionError.class).isThrownBy(server::verify);

        restClient.delete().uri("/reservations/{id}", "r-1").retrieve().toBodilessEntity();
        server.verify();
    }

    @Test
    void exchangeSkipsStatusHandlers() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://inventory.example.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://inventory.example.com/stock/NOPE"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        server.expect(requestTo("https://inventory.example.com/stock/NOPE"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        RestClient restClient = builder.build();

        HttpStatusCode status = restClient.get().uri("/stock/{sku}", "NOPE")
                .exchange((request, response) -> response.getStatusCode());
        assertThat(status).isEqualTo(HttpStatus.NOT_FOUND);

        assertThatExceptionOfType(HttpClientErrorException.NotFound.class).isThrownBy(() ->
                restClient.get().uri("/stock/{sku}", "NOPE").retrieve().toBodilessEntity());
    }

    @Test
    void settingARequestFactoryAfterBindingBypassesTheMockServer() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:1");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost:1/stock/KB-42")).andRespond(withNoContent());

        HttpClientSettings settings = HttpClientSettings.defaults().withReadTimeout(Duration.ofSeconds(1));
        RestClient restClient = builder
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .build();

        // Nothing listens on port 1, so a real connection attempt fails.
        assertThatExceptionOfType(ResourceAccessException.class).isThrownBy(() ->
                restClient.get().uri("/stock/{sku}", "KB-42").retrieve().toBodilessEntity());
    }
}
