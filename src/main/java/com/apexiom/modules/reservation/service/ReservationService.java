package com.apexiom.modules.reservation.service;

import com.apexiom.core.exceptions.RestaurantClosedException;
import com.apexiom.modules.guest.entity.Guest;
import com.apexiom.modules.guest.repository.GuestRepository;
import com.apexiom.modules.openingHours.service.OpeningHoursService;
import com.apexiom.modules.reservation.dto.request.ReservationRequestDTO;
import com.apexiom.modules.reservation.dto.response.ReservationResponseDTO;
import com.apexiom.modules.reservation.entity.Reservation;
import com.apexiom.modules.reservation.mapper.ReservationMapper;
import com.apexiom.modules.reservation.repository.ReservationRepository;
import com.apexiom.modules.restaurantTable.entity.RestaurantTable;
import com.apexiom.modules.restaurantTable.repository.RestaurantTableRepository;
import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final RestaurantTableRepository tableRepository;
    private final UserRepository userRepository;
    private final OpeningHoursService openingHoursService;

    /* ================= AUTH ================= */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /* ================= CREATE (ADMIN) ================= */
    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO dto) {

        User user = getCurrentUser();

        //check date
        if (dto.getDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Past date not allowed");
        }

        // check restaurant open
        if (!openingHoursService.isRestaurantOpenAt(
                user.getRestaurant().getId(),
                dto.getDate().getDayOfWeek()
                        .name()
                        .substring(0, 1).toUpperCase()
                        + dto.getDate().getDayOfWeek()
                        .name()
                        .substring(1).toLowerCase(),
                dto.getTime()
        )) {
            throw new RestaurantClosedException("Restaurant closed");
        }

        // guest auto
        Guest guest;
        if (dto.getGuestId() == null || dto.getGuestId() == 0) {
            guest = new Guest();
            guest.setName(dto.getGuestName());
            guest.setEmail(dto.getGuestEmail());
            guest.setPhone(dto.getGuestPhone());
            guest.setRestaurant(user.getRestaurant());
            guest = guestRepository.save(guest);
        } else {
            guest = guestRepository.findById(dto.getGuestId())
                    .orElseThrow(() -> new RuntimeException("Guest not found"));
        }

        // 4️⃣ table
        RestaurantTable table = tableRepository.findById(dto.getTableId())
                .orElseThrow(() -> new RuntimeException("Table not found"));

        // (2h + 10min)  calcul end date
        LocalTime endTime = dto.getTime()
                .plusHours(2)
                .plusMinutes(10);

        // 6️⃣ check overlap
        boolean conflict = !reservationRepository
                .findOverlappingReservations(
                        table.getId(),
                        dto.getDate(),
                        dto.getTime(),
                        endTime
                ).isEmpty();

        if (conflict) {
            throw new RuntimeException("Table not available at this time");
        }

        // 7️⃣ create reservation
        Reservation reservation = Reservation.builder()
                .date(dto.getDate())
                .startTime(dto.getTime())
                .endTime(endTime)
                .numberOfGuests(dto.getNumberOfGuests())
                .status(dto.getStatus() != null
                        ? dto.getStatus()
                        : Reservation.ReservationStatus.ACTIVE)
                .source(Reservation.ReservationSource.ADMIN)
                .guest(guest)
                .table(table)
                .owner(user)
                .build();

        // 8️⃣ save
        return ReservationMapper.toResponse(
                reservationRepository.save(reservation)
        );
    }


    /* ================= READ ================= */
    public ReservationResponseDTO getReservationById(Long id) {
        User user = getCurrentUser();

        Reservation reservation = reservationRepository
                .findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Access denied"));

        return ReservationMapper.toResponse(reservation);
    }

    public List<ReservationResponseDTO> getAllReservations() {
        User user = getCurrentUser();

        return reservationRepository.findByOwnerId(user.getId())
                .stream()
                .map(ReservationMapper::toResponse)
                .collect(Collectors.toList());
    }

    /* ================= UPDATE ================= */
    @Transactional
    public ReservationResponseDTO updateReservation(Long id, ReservationRequestDTO dto) {
        User user = getCurrentUser();

        Reservation reservation = reservationRepository
                .findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Access denied"));

        reservation.setDate(dto.getDate());
        reservation.setStartTime(dto.getTime());
        reservation.setNumberOfGuests(dto.getNumberOfGuests());

        if (dto.getStatus() != null) {
            reservation.setStatus(dto.getStatus());
        }

        return ReservationMapper.toResponse(
                reservationRepository.save(reservation)
        );
    }

    /* ================= DELETE ================= */
    @Transactional
    public void deleteReservation(Long id) {
        User user = getCurrentUser();

        Reservation reservation = reservationRepository
                .findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new RuntimeException("Access denied"));

        RestaurantTable table = reservation.getTable();
        table.setReserved(false);
        table.setReservationTime(null);
        tableRepository.save(table);

        reservationRepository.delete(reservation);
    }

    /* ================= SITE WEB ================= */
    @Transactional
    public ReservationResponseDTO createReservationSiteWeb(
            Long restaurantId,
            String guestName,
            String guestEmail,
            String guestPhone,
            Long tableId,
            String date,
            String time,
            int guests) {

        /* ========== VALIDATION (VERY IMPORTANT) ========== */
        if (guestName == null || guestName.isBlank()) {
            throw new IllegalArgumentException("Guest name is required");
        }
        if (guestEmail == null || guestEmail.isBlank()) {
            throw new IllegalArgumentException("Guest email is required");
        }
        if (guestPhone == null || guestPhone.isBlank()) {
            throw new IllegalArgumentException("Guest phone is required");
        }
        if (tableId == null) {
            throw new IllegalArgumentException("Table id is required");
        }
        if (guests <= 0) {
            throw new IllegalArgumentException("Number of guests must be greater than 0");
        }

        /* ========== PARSE DATE & TIME ========== */
        LocalDate reservationDate;
        LocalTime reservationTime;
        try {
            reservationDate = LocalDate.parse(date);
            reservationTime = LocalTime.parse(time);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date or time format");
        }

        /* ========== PAST DATE NOT ALLOWED ========== */
        if (reservationDate.isBefore(LocalDate.now()) ||
                (reservationDate.isEqual(LocalDate.now()) && reservationTime.isBefore(LocalTime.now()))) {
            throw new RuntimeException("Past date not allowed");
        }

        /* ========== TABLE ========== */
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new RuntimeException("Table not found"));

        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new RuntimeException("Wrong restaurant");
        }

        /* ========== GUEST (CREATE OR UPDATE EXISTING) ========== */
        Guest guest = guestRepository.findByEmailAndRestaurantId(guestEmail, restaurantId)
                .map(existing -> {
                    // Update existing guest info if needed
                    if (existing.getPhone() == null || existing.getPhone().isBlank()) {
                        existing.setPhone(guestPhone);
                    }
                    if (existing.getName() == null || existing.getName().isBlank()) {
                        existing.setName(guestName);
                    }
                    return guestRepository.save(existing);
                })
                .orElseGet(() -> {
                    // Create new guest with all required fields
                    Guest g = new Guest();
                    g.setName(guestName);
                    g.setEmail(guestEmail);
                    g.setPhone(guestPhone);
                    g.setRestaurant(table.getRestaurant()); // IMPORTANT: Set restaurant
                    return guestRepository.save(g);
                });

        /* ========== RESTAURANT OPEN CHECK ========== */
        String dayOfWeek = reservationDate.getDayOfWeek().name();
        String formattedDay = dayOfWeek.substring(0, 1).toUpperCase() +
                dayOfWeek.substring(1).toLowerCase();

        if (!openingHoursService.isRestaurantOpenAtPublic(
                restaurantId, formattedDay, reservationTime)) {
            throw new RestaurantClosedException(
                    "Restaurant closed at the selected date/time"
            );
        }

        /* ========== TABLE AVAILABILITY ========== */
        LocalTime startTime = reservationTime;
        LocalTime endTime = startTime.plusHours(2).plusMinutes(10);

        boolean tableAlreadyReserved = reservationRepository.existsByTableIdAndDateAndTimeOverlap(
                tableId, reservationDate, startTime, endTime
        );

        if (tableAlreadyReserved) {
            throw new RuntimeException("Table not available at the selected time");
        }

        /* ========== CREATE RESERVATION ========== */
        Reservation reservation = Reservation.builder()
                .date(reservationDate)
                .startTime(startTime)
                .endTime(endTime)
                .numberOfGuests(guests)
                .guest(guest)
                .table(table)
                .status(Reservation.ReservationStatus.ACTIVE)
                .source(Reservation.ReservationSource.SITE_WEB)
                .owner(table.getRestaurant().getOwner())
                .build();

        table.setReserved(true);
        tableRepository.save(table);

        return ReservationMapper.toResponse(
                reservationRepository.save(reservation)
        );
    }


    /* ================= GOOGLE (EXTERNAL) ================= */
//    @Transactional
//    public ReservationResponseDTO createReservationGoogle(
//            Long restaurantId,
//            String guestName,
//            String guestEmail,
//            String guestPhone,
//            Long tableId,
//            String date,
//            String time,
//            int guests) {
//
//        RestaurantTable table = tableRepository.findById(tableId)
//                .orElseThrow(() -> new RuntimeException("Table not found"));
//
//        if (!table.getRestaurant().getId().equals(restaurantId)) {
//            throw new RuntimeException("Wrong restaurant");
//        }
//
//        Guest guest = guestRepository.findByEmail(guestEmail)
//                .orElseGet(() -> {
//                    Guest g = new Guest();
//                    g.setName(guestName);
//                    g.setEmail(guestEmail);
//                    g.setPhone(guestPhone);
//                    return guestRepository.save(g);
//                });
//
//        if (!openingHoursService.isRestaurantOpenAtPublic(restaurantId,
//                LocalDate.parse(date).getDayOfWeek().name(),
//                LocalTime.parse(time))) {
//            throw new RestaurantClosedException("Restaurant closed");
//        }
//
//        Reservation reservation = Reservation.builder()
//                .date(LocalDate.parse(date))
//                .time(LocalTime.parse(time))
//                .numberOfGuests(guests)
//                .guest(guest)
//                .table(table)
//                .owner(table.getRestaurant().getOwner())
//                .status(Reservation.ReservationStatus.ACTIVE)
//                .source(Reservation.ReservationSource.GOOGLE)
//                .build();
//
//        table.setReserved(true);
//        tableRepository.save(table);
//
//        return ReservationMapper.toResponse(
//                reservationRepository.save(reservation)
//        );
//    }
}
