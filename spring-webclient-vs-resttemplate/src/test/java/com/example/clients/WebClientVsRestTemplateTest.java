package com.example.clients;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.clients.ProductPage.Price;
import com.example.clients.ProductPage.Product;
import com.example.clients.ProductPage.Stock;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@SuppressWarnings("removal")
class WebClientVsRestTemplateTest {

    static final FakeShopApi api = new FakeShopApi();

    static final ProductPage EXPECTED = new ProductPage(
            new Product(1, "Mechanical keyboard"), new Price(89.5, "EUR"), new Stock(12));

    @DynamicPropertySource
    static void apiUrl(DynamicPropertyRegistry registry) {
        registry.add("shop.api-url", api::url);
    }

    @AfterAll
    static void stopApi() {
        api.close();
    }

    @Autowired RestTemplateShop restTemplateShop;
    @Autowired RestClientShop restClientShop;
    @Autowired WebClientShop webClientShop;
    @Autowired RestTemplate restTemplate;
    @Autowired RestClient restClient;
    @Autowired WebClient webClient;
    @LocalServerPort int port;

    static boolean warm;

    @BeforeEach
    void warmUpOnce() {
        // Open connections and load classes first, so the timings compare the clients and not the JVM start
        if (!warm) {
            restTemplateShop.load(1);
            restClientShop.load(1);
            webClientShop.load(1).block();
            warm = true;
        }
        api.reset();
    }

    @Test
    void restTemplateSendsOneRequestAtATime() throws Exception {
        assertThat(timed("RestTemplate, 3 calls", () -> restTemplateShop.load(1))).isEqualTo(EXPECTED);
        assertThat(api.peakConcurrency()).isEqualTo(1);
    }

    @Test
    void restClientAlsoSendsOneRequestAtATime() throws Exception {
        assertThat(timed("RestClient, 3 calls", () -> restClientShop.load(1))).isEqualTo(EXPECTED);
        assertThat(api.peakConcurrency()).isEqualTo(1);
    }

    @Test
    void webClientSendsAllThreeTogether() throws Exception {
        assertThat(timed("WebClient, 3 calls", () -> webClientShop.load(1).block())).isEqualTo(EXPECTED);
        assertThat(api.peakConcurrency()).isEqualTo(3);
    }

    @Test
    void nothingIsSentWithoutASubscriber() throws Exception {
        webClientShop.load(1);
        Thread.sleep(200);
        assertThat(api.requests).hasValue(0);
    }

    @Test
    void tenThreadsLimitRestTemplateButNotWebClient() throws Exception {
        ExecutorService tenThreads = Executors.newFixedThreadPool(10);
        List<Callable<Product>> calls = IntStream.range(0, 100)
                .<Callable<Product>>mapToObj(i -> () ->
                        restTemplate.getForObject(api.url() + "/products/1", Product.class))
                .toList();
        try {
            timed("RestTemplate, 100 calls on 10 threads", () -> tenThreads.invokeAll(calls));
        } finally {
            tenThreads.shutdown();
        }
        assertThat(api.peakConcurrency()).isEqualTo(10);

        api.reset();
        List<Product> products = timed("WebClient, 100 calls from 1 thread", () -> Flux.range(0, 100)
                .flatMap(i -> webClient.get().uri("/products/1").retrieve().bodyToMono(Product.class), 100)
                .collectList()
                .block());
        assertThat(products).hasSize(100);
        assertThat(api.peakConcurrency()).isGreaterThan(10);
    }

    @Test
    void webClientReadsAStreamWhileItIsStillOpen() {
        String first = webClientShop.priceTicks().blockFirst();
        assertThat(first).isEqualTo("tick-1");
        assertThat(api.ticksFinished).isFalse();

        api.reset();
        String everything = restTemplate.getForObject(api.url() + "/ticks", String.class);
        assertThat(everything).contains("tick-1", "tick-2", "tick-3");
        assertThat(api.ticksFinished).isTrue();
    }

    @Test
    void a404ThrowsADifferentExceptionInWebClient() {
        assertThatThrownBy(() -> restTemplate.getForObject(api.url() + "/missing", String.class))
                .isInstanceOf(HttpClientErrorException.NotFound.class);

        assertThatThrownBy(() -> restClient.get().uri("/missing").retrieve().body(String.class))
                .isInstanceOf(HttpClientErrorException.NotFound.class);

        assertThatThrownBy(() -> webClient.get().uri("/missing").retrieve().bodyToMono(String.class).block())
                .isInstanceOf(WebClientResponseException.NotFound.class)
                .isNotInstanceOf(HttpClientErrorException.class);
    }

    @Test
    void oneTimeoutSettingCoversAllThreeClients() {
        assertThatThrownBy(() -> restTemplate.getForObject(api.url() + "/slow", String.class))
                .isInstanceOf(ResourceAccessException.class);

        assertThatThrownBy(() -> restClient.get().uri("/slow").retrieve().body(String.class))
                .isInstanceOf(ResourceAccessException.class);

        assertThatThrownBy(() -> webClient.get().uri("/slow").retrieve().bodyToMono(String.class).block())
                .isInstanceOf(WebClientRequestException.class);
    }

    @Test
    void blockInsideAReactiveCallbackFails() {
        Mono<Price> wrong = webClient.get().uri("/products/1").retrieve().bodyToMono(Product.class)
                .map(product -> webClient.get().uri("/prices/{id}", product.id())
                        .retrieve().bodyToMono(Price.class).block());

        assertThatThrownBy(wrong::block)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("block()/blockFirst()/blockLast() are blocking");

        Mono<Price> right = webClient.get().uri("/products/1").retrieve().bodyToMono(Product.class)
                .flatMap(product -> webClient.get().uri("/prices/{id}", product.id())
                        .retrieve().bodyToMono(Price.class));

        assertThat(right.block()).isEqualTo(new Price(89.5, "EUR"));
    }

    @Test
    void aSpringMvcControllerCanReturnTheMono() {
        RestTestClient client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();

        client.get().uri("/parallel/1").exchange()
                .expectStatus().isOk()
                .expectBody(ProductPage.class).isEqualTo(EXPECTED);
        assertThat(api.peakConcurrency()).isEqualTo(3);

        client.get().uri("/blocking/1").exchange()
                .expectStatus().isOk()
                .expectBody(ProductPage.class).isEqualTo(EXPECTED);
    }

    @Test
    void subscribeInMainPrintsNothingButBlockDoes() throws Exception {
        assertThat(runMain(SubscribeInMain.class)).doesNotContain("Mechanical keyboard");
        assertThat(runMain(BlockInMain.class)).contains("Mechanical keyboard");
    }

    /** Runs a main class in its own JVM and returns what it printed. */
    private static String runMain(Class<?> mainClass) throws Exception {
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Process process = new ProcessBuilder(
                System.getProperty("java.home") + "/bin/java", "-cp", classpath,
                mainClass.getName(), api.url())
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        String output = new String(process.getInputStream().readAllBytes());
        assertThat(process.waitFor(30, TimeUnit.SECONDS)).isTrue();
        assertThat(process.exitValue()).isZero();
        return output;
    }

    private static <T> T timed(String label, Callable<T> work) throws Exception {
        long start = System.nanoTime();
        T result = work.call();
        System.out.printf("TIMING %s: %d ms%n", label, (System.nanoTime() - start) / 1_000_000);
        return result;
    }
}
