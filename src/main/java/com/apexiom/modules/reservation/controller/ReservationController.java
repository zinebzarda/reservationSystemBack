package com.apexiom.modules.reservation.controller;

import com.apexiom.modules.reservation.dto.request.ReservationRequestDTO;
import com.apexiom.modules.reservation.dto.response.ReservationResponseDTO;
import com.apexiom.modules.reservation.service.ReservationExpirationService;
import com.apexiom.modules.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Reservation management")
@SecurityRequirement(name = "Bearer Authentication")
public class ReservationController {

    private final ReservationService reservationService;
    private final ReservationExpirationService reservationExpirationService;

    /* ================= ADMIN ================= */

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create reservation (Admin)")
    public ResponseEntity<ReservationResponseDTO> create(
            @RequestBody ReservationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(dto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get reservation by id")
    public ResponseEntity<ReservationResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all reservations")
    public ResponseEntity<List<ReservationResponseDTO>> getAll() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update reservation")
    public ResponseEntity<ReservationResponseDTO> update(
            @PathVariable Long id,
            @RequestBody ReservationRequestDTO dto) {
        return ResponseEntity.ok(reservationService.updateReservation(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete reservation")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }

    /* ================= SITE WEB ================= */

    @PostMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Create reservation (Site Web)")
    public ResponseEntity<ReservationResponseDTO> createSiteWeb(
            @PathVariable Long restaurantId,
            @RequestBody ReservationRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservationSiteWeb(
                        restaurantId,
                        dto.getGuestName(),
                        dto.getGuestEmail(),
                        dto.getGuestPhone(),
                        dto.getTableId(),
                        dto.getDate().toString(),
                        dto.getTime().toString(),
                        dto.getNumberOfGuests()
                ));
    }

    /* ================= GOOGLE (EXTERNAL) ================= */
//
//    @PostMapping("/google/restaurant/{restaurantId}")
//    @Operation(summary = "Create reservation (Google)")
//    public ResponseEntity<ReservationResponseDTO> createGoogle(
//            @PathVariable Long restaurantId,
//            @RequestBody Map<String, String> body) {
//
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(reservationService.createReservationGoogle(
//                        restaurantId,
//                        body.get("guestName"),
//                        body.get("guestEmail"),
//                        body.get("guestPhone"),
//                        Long.parseLong(body.get("tableId")),
//                        body.get("date"),
//                        body.get("time"),
//                        Integer.parseInt(body.get("numberOfGuests"))
//                ));
//    }

    /* ================= MAINTENANCE ================= */

    @PostMapping("/expire-old")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Expire old reservations manually")
    public ResponseEntity<String> expireOldReservations() {
        reservationExpirationService.expireOldReservationsManually();
        return ResponseEntity.ok("Old reservations expired successfully");
    }
}
