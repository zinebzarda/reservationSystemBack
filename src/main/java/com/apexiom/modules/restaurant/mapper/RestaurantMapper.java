package com.apexiom.modules.restaurant.mapper;

import com.apexiom.modules.restaurant.dto.request.RestaurantRequestDTO;
import com.apexiom.modules.restaurant.dto.response.RestaurantResponseDTO;
import com.apexiom.modules.restaurant.entity.Restaurant;

public class RestaurantMapper {
    public static Restaurant toEntity(RestaurantRequestDTO dto) {
        if (dto == null)
            return null;
        return Restaurant.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .type(dto.getType())
                .build();
    }

    public static RestaurantResponseDTO toResponse(Restaurant restaurant) {
        if (restaurant == null)
            return null;
        return RestaurantResponseDTO.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .type(restaurant.getType())
                .ownerId(restaurant.getOwner().getId())
                .build();
    }
}
