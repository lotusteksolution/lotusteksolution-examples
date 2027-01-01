package com.lotusteksolution.ticketing;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {

    private static final Duration DEFAULT_HOLD = Duration.ofMinutes(10);

    private final TicketBookingService bookingService;

    public BookingController(TicketBookingService bookingService) {
        this.bookingService = bookingService;
    }

    public record HoldRequest(String userId, List<Long> seatIds) {
    }

    public record ConfirmRequest(String userId) {
    }

    @GetMapping("/events/{eventId}/seats")
    public List<TicketBookingService.SeatView> getSeatMap(@PathVariable Long eventId) {
        return bookingService.listSeatMap(eventId);
    }

    @PostMapping("/holds")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketBookingService.HoldReceipt holdSeats(@RequestBody HoldRequest request) {
        return bookingService.holdSeatsWithRowLock(request.seatIds(), request.userId(), DEFAULT_HOLD);
    }

    @PostMapping("/bookings/{holdToken}/confirm")
    public Booking confirmBooking(@PathVariable String holdToken, @RequestBody ConfirmRequest request) {
        return bookingService.confirmPayment(holdToken, request.userId());
    }

    @ExceptionHandler(SeatUnavailableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleSeatUnavailable(SeatUnavailableException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(HoldExpiredException.class)
    @ResponseStatus(HttpStatus.GONE)
    public Map<String, String> handleHoldExpired(HoldExpiredException ex) {
        return Map.of("error", ex.getMessage());
    }
}
