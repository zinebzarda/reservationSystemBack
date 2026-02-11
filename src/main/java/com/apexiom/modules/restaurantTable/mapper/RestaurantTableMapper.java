package com.apexiom.modules.restaurantTable.mapper;

import com.apexiom.modules.restaurantTable.dto.request.RestaurantTableRequestDTO;
import com.apexiom.modules.restaurantTable.dto.response.RestaurantTableResponseDTO;
import com.apexiom.modules.restaurantTable.entity.RestaurantTable;
import com.apexiom.modules.restaurant.entity.Restaurant;
import com.apexiom.modules.user.entity.User;

public class RestaurantTableMapper {

    // Mapper DTO -> Entity avec restaurant et propriétaire optionnel
    public static RestaurantTable toEntity(RestaurantTableRequestDTO dto, Restaurant restaurant, User owner) {
        if (dto == null || restaurant == null) {
            throw new IllegalArgumentException("DTO and Restaurant must not be null");
        }

        return RestaurantTable.builder()
                .numTable(dto.getNumTable())
                .chairs(dto.getChairs())
                .location(dto.getLocation())
                .type(dto.getType())
                .reserved(false)
                .reservationTime(null)
                .restaurant(restaurant)
                .owner(owner)
                .build();
    }

    // Mapper Entity -> Response DTO
    public static RestaurantTableResponseDTO toResponse(RestaurantTable table) {
        if (table == null) return null;

        return RestaurantTableResponseDTO.builder()
                .id(table.getId())
                .numTable(table.getNumTable())
                .chairs(table.getChairs())
                .location(table.getLocation())
                .type(table.getType())
                .reserved(table.getReserved())
                .time(table.getReservationTime())
                .restaurantId(table.getRestaurant() != null ? table.getRestaurant().getId() : null)
                .ownerId(table.getOwner() != null ? table.getOwner().getId() : null)
                .build();
    }

    // Mise à jour d'une entity existante à partir d'un DTO
    public static void updateEntityFromDTO(RestaurantTable table, RestaurantTableRequestDTO dto) {
        if (table == null || dto == null) return;

        table.setNumTable(dto.getNumTable());
        table.setChairs(dto.getChairs());
        table.setLocation(dto.getLocation());
        table.setType(dto.getType());
        // Ne pas mettre à jour owner ou restaurant ici pour éviter les conflits
    }
}
