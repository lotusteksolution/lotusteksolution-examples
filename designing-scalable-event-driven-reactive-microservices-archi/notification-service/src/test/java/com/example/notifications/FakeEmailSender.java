package com.example.notifications;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import reactor.core.publisher.Mono;

/**
 * The address decides what happens: "down@" always fails, "flaky@" fails once,
 * "slow@" takes 500 ms, everything else is sent at once.
 */
class FakeEmailSender implements EmailSender {

    final List<String> attempts = new CopyOnWriteArrayList<>();
    final List<String> sent = new CopyOnWriteArrayList<>();
    final AtomicInteger inFlight = new AtomicInteger();
    final AtomicInteger maxInFlight = new AtomicInteger();

    @Override
    public Mono<Void> sendOrderConfirmation(OrderCreatedEvent event) {
        return Mono.defer(() -> {
            String id = event.orderId();
            attempts.add(id);
            String to = event.customerEmail();
            if (to.startsWith("down@") || (to.startsWith("flaky@") && attemptsFor(id) == 1)) {
                return Mono.delay(Duration.ofMillis(50))
                        .then(Mono.error(new IllegalStateException("email provider is down")));
            }
            maxInFlight.accumulateAndGet(inFlight.incrementAndGet(), Math::max);
            Duration latency = to.startsWith("slow@") ? Duration.ofMillis(500) : Duration.ZERO;
            return Mono.delay(latency).doOnNext(tick -> {
                inFlight.decrementAndGet();
                sent.add(id);
            }).then();
        });
    }

    long attemptsFor(String orderId) {
        return attempts.stream().filter(orderId::equals).count();
    }

    long sentFor(String orderId) {
        return sent.stream().filter(orderId::equals).count();
    }
}
