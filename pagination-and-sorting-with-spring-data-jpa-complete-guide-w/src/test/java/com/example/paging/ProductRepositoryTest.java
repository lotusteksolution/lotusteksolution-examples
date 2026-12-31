package com.example.paging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;

import jakarta.persistence.EntityManagerFactory;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class ProductRepositoryTest {

    private static final Sort HIGHEST_PRICE_FIRST = Sort.by("price").descending().and(Sort.by("id").descending());

    @Autowired
    private ProductRepository repository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void tenProductsPricedOneToTen() {
        repository.saveAllAndFlush(IntStream.rangeClosed(1, 10)
                .mapToObj(i -> product("P" + i, i))
                .toList());
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    @Test
    void offsetPagingRepeatsARowWhenSomeoneInsertsBetweenRequests() {
        List<String> first = names(repository.findAll(PageRequest.of(0, 3, HIGHEST_PRICE_FIRST)));
        repository.saveAndFlush(product("NEW", 99));
        List<String> second = names(repository.findAll(PageRequest.of(1, 3, HIGHEST_PRICE_FIRST)));

        assertThat(first).containsExactly("P10", "P9", "P8");
        assertThat(second).containsExactly("P8", "P7", "P6"); // P8 again
    }

    @Test
    void offsetPagingSkipsARowWhenSomeoneDeletesBetweenRequests() {
        Page<Product> first = repository.findAll(PageRequest.of(0, 3, HIGHEST_PRICE_FIRST));
        repository.delete(first.getContent().get(0));
        repository.flush();
        List<String> second = names(repository.findAll(PageRequest.of(1, 3, HIGHEST_PRICE_FIRST)));

        assertThat(second).containsExactly("P6", "P5", "P4"); // nobody ever saw P7
    }

    @Test
    void keysetScrollingContinuesAfterTheLastSeenRow() {
        Window<Product> first = repository.findAllByOrderByPriceDescIdDesc(
                ScrollPosition.keyset(), Limit.of(3));
        repository.saveAndFlush(product("NEW", 99));
        Window<Product> second = repository.findAllByOrderByPriceDescIdDesc(
                first.positionAt(first.size() - 1), Limit.of(3));

        assertThat(names(first)).containsExactly("P10", "P9", "P8");
        assertThat(names(second)).containsExactly("P7", "P6", "P5");
    }

    @Test
    void pageRunsTwoQueriesSliceAndWindowRunOne() {
        Pageable pageable = PageRequest.of(0, 3, HIGHEST_PRICE_FIRST);

        assertThat(queriesFor(() -> repository.findAll(pageable))).isEqualTo(2);
        assertThat(queriesFor(() -> repository.findSliceBy(pageable))).isEqualTo(1);
        assertThat(queriesFor(() -> repository.findAllByOrderByPriceDescIdDesc(
                ScrollPosition.keyset(), Limit.of(3)))).isEqualTo(1);
    }

    @Test
    void pageSkipsTheCountWhenTheFirstPageIsNotFull() {
        assertThat(queriesFor(() -> repository.findAll(PageRequest.of(0, 50)))).isEqualTo(1);
    }

    @Test
    void idTiebreakerReturnsEveryTiedRowExactlyOnce() {
        repository.saveAllAndFlush(IntStream.rangeClosed(1, 40)
                .mapToObj(i -> product("Tied " + i, 5))
                .toList());

        List<Long> seen = new ArrayList<>();
        Pageable next = ProductSort.safe(PageRequest.of(0, 7, Sort.by("price")));
        while (next.isPaged()) {
            Page<Product> page = repository.findAll(next);
            page.forEach(product -> seen.add(product.getId()));
            next = page.nextPageable();
        }

        assertThat(seen).hasSize(50).doesNotHaveDuplicates();
    }

    @Test
    void unknownSortPropertyThrows() {
        Pageable pageable = PageRequest.of(0, 3, Sort.by("nope"));

        assertThatThrownBy(() -> repository.findAll(pageable))
                .isInstanceOf(PropertyReferenceException.class);
    }

    private long queriesFor(Runnable call) {
        statistics.clear();
        call.run();
        return statistics.getPrepareStatementCount();
    }

    private static Product product(String name, int price) {
        return new Product(name, "books", BigDecimal.valueOf(price));
    }

    private static List<String> names(Iterable<Product> products) {
        List<String> names = new ArrayList<>();
        products.forEach(product -> names.add(product.getName()));
        return names;
    }
}
