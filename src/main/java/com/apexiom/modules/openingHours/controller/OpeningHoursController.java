package com.apexiom.modules.openingHours.controller;

import com.apexiom.modules.openingHours.dto.request.OpeningHoursRequestDTO;
import com.apexiom.modules.openingHours.dto.response.OpeningHoursResponseDTO;
import com.apexiom.modules.openingHours.service.OpeningHoursService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/opening-hours")
@RequiredArgsConstructor
public class OpeningHoursController {

    private final OpeningHoursService openingHoursService;

    @GetMapping
    public ResponseEntity<List<OpeningHoursResponseDTO>> getAllOpeningHours() {
        return ResponseEntity.ok(openingHoursService.getAllOpeningHours());
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<OpeningHoursResponseDTO>> getOpeningHoursByRestaurant(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(openingHoursService.getOpeningHoursByRestaurant(restaurantId));
    }

    @GetMapping("/day/{dayOfWeek}")
    public ResponseEntity<List<OpeningHoursResponseDTO>> getOpeningHoursByDay(
            @PathVariable String dayOfWeek) {
        return ResponseEntity.ok(openingHoursService.getOpeningHoursByDay(dayOfWeek));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OpeningHoursResponseDTO> getOpeningHoursById(@PathVariable Long id) {
        return ResponseEntity.ok(openingHoursService.getOpeningHoursById(id));
    }

    @PostMapping
    public ResponseEntity<OpeningHoursResponseDTO> createOpeningHours(
            @Valid @RequestBody OpeningHoursRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(openingHoursService.createOpeningHours(requestDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OpeningHoursResponseDTO> updateOpeningHours(
            @PathVariable Long id,
            @Valid @RequestBody OpeningHoursRequestDTO requestDTO) {
        return ResponseEntity.ok(openingHoursService.updateOpeningHours(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOpeningHours(@PathVariable Long id) {
        openingHoursService.deleteOpeningHours(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurant/{restaurantId}/day/{dayOfWeek}/open-hours")
    public ResponseEntity<List<OpeningHoursResponseDTO>> getOpenHoursForDay(
            @PathVariable Long restaurantId,
            @PathVariable String dayOfWeek) {
        return ResponseEntity.ok(openingHoursService.getOpenHoursForDay(restaurantId, dayOfWeek));
    }

    @GetMapping("/restaurant/{restaurantId}/day/{dayOfWeek}/time/{time}/is-open")
    public ResponseEntity<Boolean> isRestaurantOpenAt(
            @PathVariable Long restaurantId,
            @PathVariable String dayOfWeek,
            @PathVariable String time) {
        LocalTime localTime = LocalTime.parse(time);
        return ResponseEntity.ok(openingHoursService.isRestaurantOpenAt(restaurantId, dayOfWeek, localTime));
    }

    // Public endpoints for external guests (no authentication required)
    @GetMapping("/public/restaurant/{restaurantId}/day/{dayOfWeek}/open-hours")
    public ResponseEntity<List<OpeningHoursResponseDTO>> getOpenHoursForDayPublic(
            @PathVariable Long restaurantId,
            @PathVariable String dayOfWeek) {
        return ResponseEntity.ok(openingHoursService.getOpenHoursForDayPublic(restaurantId, dayOfWeek));
    }

    @GetMapping("/public/restaurant/{restaurantId}/day/{dayOfWeek}/time/{time}/is-open")
    public ResponseEntity<Boolean> isRestaurantOpenAtPublic(
            @PathVariable Long restaurantId,
            @PathVariable String dayOfWeek,
            @PathVariable String time) {
        LocalTime localTime = LocalTime.parse(time);
        return ResponseEntity.ok(openingHoursService.isRestaurantOpenAtPublic(restaurantId, dayOfWeek, localTime));
    }
}
