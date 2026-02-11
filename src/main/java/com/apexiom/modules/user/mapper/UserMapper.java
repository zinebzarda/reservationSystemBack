package com.apexiom.modules.user.mapper;

import com.apexiom.modules.user.dto.request.UserRequestDTO;
import com.apexiom.modules.user.dto.response.UserResponseDTO;
import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.restaurant.entity.Restaurant;

public class UserMapper {
    public static User toEntity(UserRequestDTO dto) {
        if (dto == null)
            return null;

        // Créer le User
        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .website(dto.getWebsite())
                .password(dto.getPassword())
                .build();

        // Créer le Restaurant et l'associer au User si infos fournies
        if (dto.getRestaurantName() != null && !dto.getRestaurantName().isEmpty()) {
            Restaurant restaurant = Restaurant.builder()
                    .name(dto.getRestaurantName())
                    .address(dto.getRestaurantAddress())
                    .type(dto.getRestaurantType())
                    .owner(user)  // lien OneToOne
                    .build();
            user.setRestaurant(restaurant);
        }

        return user;
    }

    public static UserResponseDTO toResponse(User user) {
        if (user == null)
            return null;
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .website(user.getWebsite())
                .logoUrl(user.getLogoUrl())
                .build();
    }
}
