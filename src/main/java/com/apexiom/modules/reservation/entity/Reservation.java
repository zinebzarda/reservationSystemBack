package com.apexiom.modules.reservation.entity;

import com.apexiom.modules.restaurantTable.entity.RestaurantTable;
import com.apexiom.modules.guest.entity.Guest;
import com.apexiom.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ===== TIME ===== */
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    private int numberOfGuests;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @Enumerated(EnumType.STRING)
    private ReservationSource source;

    /* ===== RELATIONS ===== */
    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @ManyToOne
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    /* ===== AUDIT ===== */
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public enum ReservationStatus {
        ACTIVE,
        CANCELLED,
        EXPIRED,
        COMPLETED
    }

    public enum ReservationSource {
        ADMIN,
        SITE_WEB,
        GOOGLE
    }
}
