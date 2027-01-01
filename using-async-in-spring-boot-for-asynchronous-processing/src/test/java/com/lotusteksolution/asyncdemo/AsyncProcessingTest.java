package com.lotusteksolution.asyncdemo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lotusteksolution.asyncdemo.config.AsyncExceptionRecorder;
import com.lotusteksolution.asyncdemo.service.NotificationAuditLog;
import com.lotusteksolution.asyncdemo.service.NotificationResult;
import com.lotusteksolution.asyncdemo.service.NotificationService;
import com.lotusteksolution.asyncdemo.service.OrderCheckoutService;
import com.lotusteksolution.asyncdemo.service.OrderLookupService;
import com.lotusteksolution.asyncdemo.service.OrderSummary;
import java.time.Duration;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AsyncProcessingTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationAuditLog auditLog;

    @Autowired
    private OrderCheckoutService checkoutService;

    @Autowired
    private OrderLookupService lookupService;

    @Autowired
    private AsyncExceptionRecorder exceptionRecorder;

    @BeforeEach
    void setUp() {
        auditLog.clear();
        exceptionRecorder.clear();
        MDC.clear();
    }

    @Test
    void voidAsyncRunsOnCustomPoolAndPropagatesMdc() throws InterruptedException {
        String callerThread = Thread.currentThread().getName();
        MDC.put("requestId", "req-42");

        try {
            notificationService.sendReceipt("ORD-100");
        } finally {
            MDC.clear();
        }

        NotificationResult result = auditLog.awaitNext(Duration.ofSeconds(5));
        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo("ORD-100");
        assertThat(result.threadName())
                .startsWith("order-async-")
                .isNotEqualTo(callerThread);
        assertThat(result.requestId()).isEqualTo("req-42");
    }

    @Test
    void selfInvocationBypassesProxyAndRunsSynchronously() throws InterruptedException {
        String callerThread = Thread.currentThread().getName();

        notificationService.sendReceiptViaSelfCall("ORD-101");

        NotificationResult result = auditLog.awaitNext(Duration.ofSeconds(5));
        assertThat(result).isNotNull();
        assertThat(result.threadName()).isEqualTo(callerThread);
    }

    @Test
    void completableFutureAllOfRunsInParallelAndUsesNamedExecutor() throws InterruptedException {
        long startNanos = System.nanoTime();
        OrderSummary summary = checkoutService.checkout("ORD-200");
        long elapsedMillis = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();

        assertThat(summary.inventoryStatus()).isEqualTo("IN_STOCK:ORD-200");
        assertThat(summary.shippingQuote()).isEqualTo("EXPRESS_12.50");
        assertThat(summary.reportThread()).startsWith("report-async-");
        // Three 150ms tasks run in parallel (~150ms), not sequentially (~450ms)
        assertThat(elapsedMillis).isLessThan(400);

        NotificationResult receipt = auditLog.awaitNext(Duration.ofSeconds(5));
        assertThat(receipt).isNotNull();
        assertThat(receipt.threadName()).startsWith("order-async-");
    }

    @Test
    void voidAsyncExceptionTriggersUncaughtExceptionHandler() throws InterruptedException {
        notificationService.sendReceiptThatFails("ORD-ERR");

        AsyncExceptionRecorder.RecordedError error = exceptionRecorder.awaitNext(Duration.ofSeconds(5));
        assertThat(error).isNotNull();
        assertThat(error.methodName()).isEqualTo("sendReceiptThatFails");
        assertThat(error.cause())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ORD-ERR");
    }

    @Test
    void completableFutureExceptionPropagatesToCallerNotGlobalHandler() {
        assertThatThrownBy(() -> lookupService.fetchRiskScore("BLOCKED").join())
                .isInstanceOf(CompletionException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("BLOCKED");

        assertThat(checkoutService.fetchRiskScoreWithFallback("BLOCKED"))
                .isEqualTo("MANUAL_REVIEW");
        assertThat(exceptionRecorder.isEmpty()).isTrue();
    }
}
