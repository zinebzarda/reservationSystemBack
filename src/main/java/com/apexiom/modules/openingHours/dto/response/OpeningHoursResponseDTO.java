package com.apexiom.modules.openingHours.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpeningHoursResponseDTO {
    private Long id;
    private Long restaurantId;
    private String dayOfWeek;
    private Boolean isOpen;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
