package com.example.books;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.testkit.engine.EngineTestKit;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.exceptions.misusing.PotentialStubbingProblem;
import org.mockito.exceptions.misusing.UnnecessaryStubbingException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/** Runs the small test classes below with JUnit's own test kit and checks whether they pass or fail. */
class MockitoTrapsTest {

    @ExtendWith(MockitoExtension.class)
    static class UnusedStubWithMock {
        @Mock
        PriceClient priceClient;

        @Test
        void neverCallsTheStub() {
            when(priceClient.priceFor("1984")).thenReturn(BigDecimal.TEN);
        }
    }

    @ExtendWith(SpringExtension.class)
    static class UnusedStubWithMockitoBean {
        @MockitoBean
        PriceClient priceClient;

        @Test
        void neverCallsTheStub() {
            when(priceClient.priceFor("1984")).thenReturn(BigDecimal.TEN);
        }
    }

    @ExtendWith(MockitoExtension.class)
    static class WrongArgumentWithMock {
        @Mock
        BookRepository repository;
        @Mock
        PriceClient priceClient;

        @Test
        void stubsAnotherTitle() {
            when(priceClient.priceFor("  1984 ")).thenReturn(BigDecimal.TEN);
            new BookService(repository, priceClient).createBook("  1984 ", "George Orwell");
        }
    }

    @ExtendWith(MockitoExtension.class)
    static class ForgottenMock {
        @Mock
        BookRepository repository;
        @InjectMocks
        BookService bookService;

        @Test
        void priceClientIsNull() {
            bookService.createBook("1984", "George Orwell");
        }
    }

    @Test
    void unusedStubFailsWithMock() {
        assertThat(failuresOf(UnusedStubWithMock.class))
                .singleElement().isInstanceOf(UnnecessaryStubbingException.class);
    }

    @Test
    void unusedStubIsSilentWithMockitoBean() {
        assertThat(failuresOf(UnusedStubWithMockitoBean.class)).isEmpty();
    }

    @Test
    void wrongArgumentFailsWithMock() {
        assertThat(failuresOf(WrongArgumentWithMock.class))
                .singleElement().isInstanceOf(PotentialStubbingProblem.class);
    }

    @Test
    void injectMocksPassesNullForAForgottenMock() {
        assertThat(failuresOf(ForgottenMock.class))
                .singleElement().isInstanceOf(NullPointerException.class)
                .extracting(Throwable::getMessage).asString().contains("priceClient\" is null");
    }

    private static List<Throwable> failuresOf(Class<?> testClass) {
        var tests = EngineTestKit.engine("junit-jupiter")
                .selectors(selectClass(testClass))
                .execute()
                .testEvents();
        assertThat(tests.started().count()).isEqualTo(1);
        return tests.failed().stream()
                .map(event -> event.getRequiredPayload(TestExecutionResult.class))
                .map(result -> result.getThrowable().orElseThrow())
                .toList();
    }
}
