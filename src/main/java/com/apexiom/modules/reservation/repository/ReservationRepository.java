package com.apexiom.modules.reservation.repository;

import com.apexiom.modules.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByOwnerId(Long ownerId);

    Optional<Reservation> findByIdAndOwnerId(Long id, Long ownerId);

    @Query("""
SELECT r FROM Reservation r
WHERE r.table.id = :tableId
AND r.date = :date
AND r.status = 'ACTIVE'
AND (
    :startTime < r.endTime
    AND :endTime > r.startTime
)
""")
    List<Reservation> findOverlappingReservations(
            Long tableId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime
    );



    @Query("""
        SELECT COUNT(r) > 0
        FROM Reservation r
        WHERE r.table.id = :tableId
          AND r.date = :date
          AND  r.status = 'ACTIVE'
          AND (
                (:startTime < r.endTime AND :endTime > r.startTime)
          )
    """)
    boolean existsByTableIdAndDateAndTimeOverlap(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

}
