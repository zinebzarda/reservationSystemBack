package com.apexiom.modules.restaurantTable.entity;

import com.apexiom.modules.restaurant.entity.Restaurant;
import com.apexiom.modules.reservation.entity.Reservation;
import com.apexiom.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "restaurant_tables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "num_table", nullable = false)
    private String numTable;

    @Column(name = "chairs", nullable = false)
    private Integer chairs;

    @Column(name = "location", nullable = false)
    private String location; // "indoors" or "outdoors"

    @Column(name = "type")
    private String type; // "vip" or null

    @Column(name = "reserved")
    @Builder.Default
    private Boolean reserved = false;

    @Column(name = "reservation_time")
    private String reservationTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations;
}