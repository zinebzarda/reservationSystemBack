package com.apexiom.modules.reservation.dto.request;

import com.apexiom.modules.reservation.entity.Reservation.ReservationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationRequestDTO {

    private LocalDate date;
    private LocalTime time;
    private int numberOfGuests;
    private String tableType;
    private Long tableId;

    private Long guestId; // optional
    private String guestName;
    private String guestEmail;
    private String guestPhone;

    private ReservationStatus status;
}
