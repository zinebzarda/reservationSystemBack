package com.apexiom.modules.reservation.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ReservationResponseDTO {
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Integer numberOfGuests;
    private String tableType;
    private String status;
    private String source;
    private Long tableId;
    private Long guestId;
    private String guestName;
    private String guestPhone;
    private String guestEmail;
    private Long ownerId;
}
