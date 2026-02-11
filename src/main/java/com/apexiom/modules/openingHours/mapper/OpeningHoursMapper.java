package com.apexiom.modules.openingHours.mapper;

import com.apexiom.modules.openingHours.dto.request.OpeningHoursRequestDTO;
import com.apexiom.modules.openingHours.dto.response.OpeningHoursResponseDTO;
import com.apexiom.modules.openingHours.entity.OpeningHours;
import com.apexiom.modules.restaurant.entity.Restaurant;

public class OpeningHoursMapper {

    public static OpeningHours toEntity(OpeningHoursRequestDTO dto, Restaurant restaurant) {
        if (dto == null)
            return null;

        return OpeningHours.builder()
                .restaurant(restaurant)
                .dayOfWeek(dto.getDayOfWeek())
                .isOpen(dto.getIsOpen())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .build();
    }

    public static OpeningHoursResponseDTO toResponse(OpeningHours openingHours) {
        if (openingHours == null)
            return null;

        return OpeningHoursResponseDTO.builder()
                .id(openingHours.getId())
                .restaurantId(openingHours.getRestaurant() != null ? openingHours.getRestaurant().getId() : null)
                .dayOfWeek(openingHours.getDayOfWeek())
                .isOpen(openingHours.getIsOpen())
                .startTime(openingHours.getStartTime())
                .endTime(openingHours.getEndTime())
                .createdAt(openingHours.getCreatedAt())
                .updatedAt(openingHours.getUpdatedAt())
                .build();
    }

    public static void updateEntityFromDTO(OpeningHours openingHours, OpeningHoursRequestDTO dto) {
        if (openingHours == null || dto == null)
            return;

        openingHours.setDayOfWeek(dto.getDayOfWeek());
        openingHours.setIsOpen(dto.getIsOpen());
        openingHours.setStartTime(dto.getStartTime());
        openingHours.setEndTime(dto.getEndTime());
    }
}
