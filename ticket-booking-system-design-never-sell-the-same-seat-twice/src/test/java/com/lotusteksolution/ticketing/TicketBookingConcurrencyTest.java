package com.lotusteksolution.ticketing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class TicketBookingConcurrencyTest {

    static class MutableClock extends Clock {
        private final AtomicReference<Instant> current =
                new AtomicReference<>(Instant.parse("2027-01-01T18:00:00Z"));

        void setInstant(Instant instant) {
            current.set(instant);
        }

        void advance(Duration duration) {
            current.updateAndGet(t -> t.plus(duration));
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current.get();
        }
    }

    @TestConfiguration
    static class ClockTestConfig {
        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock();
        }
    }

    @Autowired
    private TicketBookingService bookingService;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MutableClock clock;

    @BeforeEach
    void resetState() {
        bookingRepository.deleteAll();
        seatRepository.deleteAll();
        clock.setInstant(Instant.parse("2027-01-01T18:00:00Z"));
    }

    @Test
    void pessimisticRowLock_allowsOnlyOneBuyerUnderContention() throws Exception {
        Seat seat = seatRepository.save(new Seat(1L, "A1"));
        int buyers = 16;

        List<TicketBookingService.HoldReceipt> wins = runConcurrently(buyers, i -> {
            try {
                return bookingService.holdSeatWithRowLock(seat.getId(), "user-" + i, Duration.ofMinutes(10));
            } catch (SeatUnavailableException ignored) {
                return null;
            }
        });

        assertThat(wins).hasSize(1);
        Seat updated = seatRepository.findById(seat.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(updated.getHoldToken()).isEqualTo(wins.getFirst().holdToken());
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void optimisticVersionCheck_blocksDoubleHoldUnderContention() throws Exception {
        Seat seat = seatRepository.save(new Seat(1L, "B4"));
        int buyers = 16;

        List<TicketBookingService.HoldReceipt> wins = runConcurrently(buyers, i -> {
            try {
                return bookingService.holdSeatOptimistic(seat.getId(), "user-" + i, Duration.ofMinutes(10));
            } catch (SeatUnavailableException ignored) {
                return null;
            }
        });

        assertThat(wins).hasSize(1);
        Seat updated = seatRepository.findById(seat.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(updated.getVersion()).isEqualTo(1L);
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void multiSeatLockingInSortedOrder_preventsDeadlocks() throws Exception {
        for (int round = 0; round < 10; round++) {
            Seat s1 = seatRepository.save(new Seat(2L, "C" + round + "-1"));
            Seat s2 = seatRepository.save(new Seat(2L, "C" + round + "-2"));

            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch go = new CountDownLatch(1);
            try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
                Future<TicketBookingService.HoldReceipt> buyerA = pool.submit(() -> {
                    ready.countDown();
                    go.await();
                    try {
                        return bookingService.holdSeatsWithRowLock(
                                List.of(s1.getId(), s2.getId()), "buyer-a", Duration.ofMinutes(10));
                    } catch (SeatUnavailableException ignored) {
                        return null;
                    }
                });
                Future<TicketBookingService.HoldReceipt> buyerB = pool.submit(() -> {
                    ready.countDown();
                    go.await();
                    try {
                        return bookingService.holdSeatsWithRowLock(
                                List.of(s2.getId(), s1.getId()), "buyer-b", Duration.ofMinutes(10));
                    } catch (SeatUnavailableException ignored) {
                        return null;
                    }
                });

                ready.await();
                go.countDown();

                TicketBookingService.HoldReceipt resA = buyerA.get();
                TicketBookingService.HoldReceipt resB = buyerB.get();

                assertThat((resA != null) ^ (resB != null)).isTrue();
                String winner = resA != null ? "buyer-a" : "buyer-b";
                assertThat(seatRepository.findById(s1.getId()).orElseThrow().getHeldByUserId()).isEqualTo(winner);
                assertThat(seatRepository.findById(s2.getId()).orElseThrow().getHeldByUserId()).isEqualTo(winner);
            }
        }
    }

    @Test
    void expiredHold_canBeClaimedWithoutCron_andLatePaymentTriggersRefund() {
        Seat seat = seatRepository.save(new Seat(3L, "D10"));

        TicketBookingService.HoldReceipt holdA =
                bookingService.holdSeatWithRowLock(seat.getId(), "buyer-a", Duration.ofMinutes(10));

        // Still held at minute 9: seat map shows HELD
        clock.advance(Duration.ofMinutes(9));
        assertThat(bookingService.listSeatMap(3L).getFirst().effectiveStatus()).isEqualTo(SeatStatus.HELD);

        // At minute 11, hold has expired implicitly (no cron job ran)
        clock.advance(Duration.ofMinutes(2));
        assertThat(bookingService.listSeatMap(3L).getFirst().effectiveStatus()).isEqualTo(SeatStatus.AVAILABLE);

        // Buyer B claims and pays for the seat
        TicketBookingService.HoldReceipt holdB =
                bookingService.holdSeatWithRowLock(seat.getId(), "buyer-b", Duration.ofMinutes(10));
        Booking confirmedB = bookingService.confirmPayment(holdB.holdToken(), "buyer-b");
        assertThat(confirmedB.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        // Buyer A's payment webhook arrives late: rejected and flagged for refund
        assertThatThrownBy(() -> bookingService.confirmPayment(holdA.holdToken(), "buyer-a"))
                .isInstanceOf(HoldExpiredException.class);

        Booking bookingA = bookingRepository.findByHoldToken(holdA.holdToken()).orElseThrow();
        assertThat(bookingA.getStatus()).isEqualTo(BookingStatus.EXPIRED_REFUND_REQUIRED);

        // Seat stays safely owned by Buyer B
        Seat finalSeat = seatRepository.findById(seat.getId()).orElseThrow();
        assertThat(finalSeat.getStatus()).isEqualTo(SeatStatus.BOOKED);
        assertThat(finalSeat.getHeldByUserId()).isEqualTo("buyer-b");
    }

    @Test
    void confirmPayment_isIdempotentOnWebhookRetries() {
        Seat seat = seatRepository.save(new Seat(4L, "E1"));
        TicketBookingService.HoldReceipt hold =
                bookingService.holdSeatWithRowLock(seat.getId(), "buyer-a", Duration.ofMinutes(10));

        Booking first = bookingService.confirmPayment(hold.holdToken(), "buyer-a");
        Booking retry = bookingService.confirmPayment(hold.holdToken(), "buyer-a");

        assertThat(first.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(retry.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(retry.getId()).isEqualTo(first.getId());
    }

    @FunctionalInterface
    interface IndexedTask<T> {
        T run(int index) throws Exception;
    }

    private <T> List<T> runConcurrently(int threads, IndexedTask<T> task) throws Exception {
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<T>> futures = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                final int index = i;
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await();
                    return task.run(index);
                }));
            }
            ready.await();
            start.countDown();

            List<T> successes = new ArrayList<>();
            for (Future<T> future : futures) {
                T result = future.get();
                if (result != null) {
                    successes.add(result);
                }
            }
            return successes;
        }
    }
}
