package com.apexiom.modules.reservation.mapper;

import com.apexiom.modules.reservation.dto.request.ReservationRequestDTO;
import com.apexiom.modules.reservation.dto.response.ReservationResponseDTO;
import com.apexiom.modules.reservation.entity.Reservation;

public class ReservationMapper {

    public static Reservation toEntity(ReservationRequestDTO dto) {
        if (dto == null) return null;

        return Reservation.builder()
                .date(dto.getDate())
                .startTime(dto.getTime())
                .numberOfGuests(dto.getNumberOfGuests())
                .build();
    }

    public static ReservationResponseDTO toResponse(Reservation r) {
        return ReservationResponseDTO.builder()
                .id(r.getId())
                .date(r.getDate())
                .time(r.getStartTime())
                .numberOfGuests(r.getNumberOfGuests())
                .status(r.getStatus().name())
                .source(r.getSource().name())
                .tableId(r.getTable() != null ? r.getTable().getId() : null)
                .guestId(r.getGuest() != null ? r.getGuest().getId() : null)
                .guestName(r.getGuest() != null ? r.getGuest().getName() : null)
                .guestPhone(r.getGuest() != null ? r.getGuest().getPhone() : null)
                .guestEmail(r.getGuest() != null ? r.getGuest().getEmail() : null)
                .ownerId(r.getOwner() != null ? r.getOwner().getId() : null)
                .build();
    }
}
