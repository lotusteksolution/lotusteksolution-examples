package com.lotusteksolution.ticketing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;

@Entity
@Table(name = "seats")
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status = SeatStatus.AVAILABLE;

    private String heldByUserId;

    private String holdToken;

    private Instant holdExpiresAt;

    @Version
    private long version;

    protected Seat() {
    }

    public Seat(Long eventId, String seatNumber) {
        this.eventId = eventId;
        this.seatNumber = seatNumber;
        this.status = SeatStatus.AVAILABLE;
    }

    public boolean isAvailableAt(Instant now) {
        if (status == SeatStatus.AVAILABLE) {
            return true;
        }
        return status == SeatStatus.HELD
                && holdExpiresAt != null
                && !holdExpiresAt.isAfter(now);
    }

    public boolean isHeldByTokenAt(String token, String userId, Instant now) {
        return status == SeatStatus.HELD
                && token != null
                && token.equals(holdToken)
                && userId != null
                && userId.equals(heldByUserId)
                && holdExpiresAt != null
                && holdExpiresAt.isAfter(now);
    }

    public void holdFor(String userId, String token, Instant expiresAt) {
        this.status = SeatStatus.HELD;
        this.heldByUserId = userId;
        this.holdToken = token;
        this.holdExpiresAt = expiresAt;
    }

    public void confirmBooking() {
        this.status = SeatStatus.BOOKED;
        this.holdExpiresAt = null;
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public String getHeldByUserId() {
        return heldByUserId;
    }

    public String getHoldToken() {
        return holdToken;
    }

    public Instant getHoldExpiresAt() {
        return holdExpiresAt;
    }

    public long getVersion() {
        return version;
    }
}
