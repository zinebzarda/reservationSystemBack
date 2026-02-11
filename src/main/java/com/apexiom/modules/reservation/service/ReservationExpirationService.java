package com.apexiom.modules.reservation.service;

import com.apexiom.modules.reservation.entity.Reservation;
import com.apexiom.modules.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationExpirationService {

    private final ReservationRepository reservationRepository;

    /**
     * Manual trigger (endpoint)
     */
    @Transactional
    public void expireOldReservationsManually() {
        expireOldReservations();
    }

    /**
     * Automatic expiration
     * Runs every 5 minutes
     */
    @Scheduled(fixedRate = 300000, initialDelay = 300000)
    @Transactional
    public void expireOldReservations() {

        LocalDateTime now = LocalDateTime.now();

        log.info(" Checking for expired reservations at: {}", now);

        List<Reservation> expiredReservations = reservationRepository.findAll()
                .stream()
                .filter(r -> {
                    //  Only check ACTIVE reservations
                    if (r.getStatus() != Reservation.ReservationStatus.ACTIVE) {
                        return false;
                    }

                    //  Combine date + endTime to get full LocalDateTime
                    LocalDateTime reservationEndDateTime = LocalDateTime.of(
                            r.getDate(),
                            r.getEndTime()
                    );

                    // Check if reservation end time has passed
                    boolean isExpired = reservationEndDateTime.isBefore(now);

                    if (isExpired) {
                        log.info("Reservation {} expired - End: {}, Now: {}",
                                r.getId(), reservationEndDateTime, now);
                    }

                    return isExpired;
                })
                .toList();

        log.info(" Found {} expired reservations to update", expiredReservations.size());

        for (Reservation reservation : expiredReservations) {
            reservation.setStatus(Reservation.ReservationStatus.EXPIRED);
            reservationRepository.save(reservation);

            log.info("Reservation {} expired automatically (Table: {}, Date: {}, End: {})",
                    reservation.getId(),
                    reservation.getTable().getNumTable(),
                    reservation.getDate(),
                    reservation.getEndTime());
        }

        if (expiredReservations.isEmpty()) {
            log.info("No expired reservations found");
        }
    }
}