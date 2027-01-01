package com.lotusteksolution.ticketing;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TicketBookingService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final Clock clock;

    public TicketBookingService(SeatRepository seatRepository,
                                BookingRepository bookingRepository,
                                Clock clock) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.clock = clock;
    }

    public record HoldReceipt(String holdToken, List<Long> seatIds, Instant expiresAt) {
    }

    public record SeatView(Long id, String seatNumber, SeatStatus effectiveStatus) {
    }

    /**
     * Strategy 1: Pessimistic row lock (SELECT ... FOR UPDATE) kept strictly inside
     * a short transaction that writes an expiring hold and commits immediately.
     */
    @Transactional
    public HoldReceipt holdSeatWithRowLock(Long seatId, String userId, Duration holdDuration) {
        Instant now = clock.instant();
        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new SeatUnavailableException("Seat not found: " + seatId));

        if (!seat.isAvailableAt(now)) {
            throw new SeatUnavailableException("Seat " + seat.getSeatNumber() + " is already taken");
        }

        String holdToken = UUID.randomUUID().toString();
        Instant expiresAt = now.plus(holdDuration);
        seat.holdFor(userId, holdToken, expiresAt);
        seatRepository.save(seat);

        bookingRepository.save(new Booking(holdToken, userId, List.of(seat.getId()), now));
        return new HoldReceipt(holdToken, List.of(seat.getId()), expiresAt);
    }

    /**
     * Multi-seat hold with deterministic lock order (ORDER BY id ASC) to prevent deadlocks
     * when concurrent buyers select overlapping seats in opposite order.
     */
    @Transactional
    public HoldReceipt holdSeatsWithRowLock(List<Long> requestedSeatIds,
                                            String userId,
                                            Duration holdDuration) {
        List<Long> sortedIds = requestedSeatIds.stream().distinct().sorted().toList();
        if (sortedIds.isEmpty()) {
            throw new IllegalArgumentException("At least one seat must be selected");
        }

        Instant now = clock.instant();
        List<Seat> seats = seatRepository.findAllByIdForUpdateOrdered(sortedIds);
        if (seats.size() != sortedIds.size()) {
            throw new SeatUnavailableException("One or more requested seats do not exist");
        }

        for (Seat seat : seats) {
            if (!seat.isAvailableAt(now)) {
                throw new SeatUnavailableException("Seat " + seat.getSeatNumber() + " is already taken");
            }
        }

        String holdToken = UUID.randomUUID().toString();
        Instant expiresAt = now.plus(holdDuration);
        for (Seat seat : seats) {
            seat.holdFor(userId, holdToken, expiresAt);
        }
        seatRepository.saveAll(seats);

        bookingRepository.save(new Booking(holdToken, userId, sortedIds, now));
        return new HoldReceipt(holdToken, sortedIds, expiresAt);
    }

    /**
     * Strategy 2: Optimistic version check (@Version). No row lock is held while reading;
     * Hibernate checks WHERE id = ? AND version = ? on flush.
     */
    @Transactional
    public HoldReceipt holdSeatOptimistic(Long seatId, String userId, Duration holdDuration) {
        Instant now = clock.instant();
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new SeatUnavailableException("Seat not found: " + seatId));

        if (!seat.isAvailableAt(now)) {
            throw new SeatUnavailableException("Seat " + seat.getSeatNumber() + " is already taken");
        }

        String holdToken = UUID.randomUUID().toString();
        Instant expiresAt = now.plus(holdDuration);
        seat.holdFor(userId, holdToken, expiresAt);

        try {
            seatRepository.saveAndFlush(seat);
        } catch (ObjectOptimisticLockingFailureException conflict) {
            throw new SeatUnavailableException("Seat " + seat.getSeatNumber() + " was taken by another buyer");
        }

        bookingRepository.save(new Booking(holdToken, userId, List.of(seat.getId()), now));
        return new HoldReceipt(holdToken, List.of(seat.getId()), expiresAt);
    }

    /**
     * Idempotent payment confirmation. Verifies the hold token still owns every seat
     * and has not expired before marking seats BOOKED.
     */
    @Transactional(noRollbackFor = HoldExpiredException.class)
    public Booking confirmPayment(String holdToken, String userId) {
        Instant now = clock.instant();
        Booking booking = bookingRepository.findByHoldTokenForUpdate(holdToken)
                .orElseThrow(() -> new HoldExpiredException("Unknown hold token: " + holdToken));

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return booking;
        }

        List<Long> sortedSeatIds = booking.getSeatIds().stream().sorted().toList();
        List<Seat> seats = seatRepository.findAllByIdForUpdateOrdered(sortedSeatIds);

        boolean stillValid = seats.size() == sortedSeatIds.size()
                && seats.stream().allMatch(seat -> seat.isHeldByTokenAt(holdToken, userId, now));

        if (!stillValid) {
            booking.setStatus(BookingStatus.EXPIRED_REFUND_REQUIRED);
            bookingRepository.save(booking);
            throw new HoldExpiredException("Hold expired before payment completed; trigger refund");
        }

        for (Seat seat : seats) {
            seat.confirmBooking();
        }
        seatRepository.saveAll(seats);

        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<SeatView> listSeatMap(Long eventId) {
        Instant now = clock.instant();
        return seatRepository.findByEventIdOrderBySeatNumberAsc(eventId).stream()
                .map(seat -> new SeatView(
                        seat.getId(),
                        seat.getSeatNumber(),
                        seat.isAvailableAt(now) ? SeatStatus.AVAILABLE : seat.getStatus()))
                .toList();
    }
}
