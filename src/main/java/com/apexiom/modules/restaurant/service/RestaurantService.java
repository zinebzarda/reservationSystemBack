package com.apexiom.modules.restaurant.service;

import com.apexiom.core.security.config.SecurityUtils;
import com.apexiom.modules.restaurant.dto.request.RestaurantRequestDTO;
import com.apexiom.modules.restaurant.dto.response.RestaurantResponseDTO;
import com.apexiom.modules.restaurant.entity.Restaurant;
import com.apexiom.modules.restaurant.mapper.RestaurantMapper;
import com.apexiom.modules.restaurant.repository.RestaurantRepository;
import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.user.repository.UserRepository;
import com.apexiom.modules.user.dto.response.UserResponseDTO;
import com.apexiom.modules.user.mapper.UserMapper;
import com.apexiom.modules.restaurantTable.dto.response.RestaurantTableResponseDTO;
import com.apexiom.modules.restaurantTable.mapper.RestaurantTableMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private static final SecureRandom random = new SecureRandom();

    // -----------------------------
    //   RANDOM ID (8 digits) ZERO COLLISION
    // -----------------------------
    private Long generateUniqueRandomId() {
        Long id;
        do {
            id = 10000000L + random.nextInt(90000000); // 8 digits
        } while (restaurantRepository.existsById(id));
        return id;
    }

    // -----------------------------
    //       CREATE
    // -----------------------------
    public RestaurantResponseDTO createRestaurant(RestaurantRequestDTO dto) {
        Restaurant restaurant = RestaurantMapper.toEntity(dto);

        // Generate random ID automatically
        restaurant.setId(generateUniqueRandomId());

        // Set owner
        if (dto.getOwnerId() != null) {
            User owner = userRepository.findById(dto.getOwnerId())
                    .orElseThrow(() -> new RuntimeException("Owner user not found"));
            restaurant.setOwner(owner);
        } else {
            Long currentUserId = securityUtils.getCurrentUserId();
            if (currentUserId == null) {
                throw new AccessDeniedException("Unauthorized: no valid user");
            }
            User owner = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            restaurant.setOwner(owner);
        }

        return RestaurantMapper.toResponse(
                restaurantRepository.save(restaurant)
        );
    }


    // Get restaurant by ID: owner only
    public RestaurantResponseDTO getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        checkOwnerOrThrow(restaurant);
        return RestaurantMapper.toResponse(restaurant);
    }

    // List all restaurants: owner sees only their own
    public List<RestaurantResponseDTO> getAllRestaurants() {
        Long currentUserId = securityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new AccessDeniedException("Unauthorized");
        }

        return restaurantRepository.findAll().stream()
                .filter(r -> r.getOwner() != null && r.getOwner().getId() == currentUserId)
                .map(RestaurantMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Public tables: none
    public List<RestaurantTableResponseDTO> getTablesPublic(Long id) {
        throw new AccessDeniedException("Access denied: no public access");
    }

    // Private tables: owner only
    public List<RestaurantTableResponseDTO> getTablesPrivate(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        checkOwnerOrThrow(restaurant);

        return restaurant.getTables().stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Update: owner only
    public RestaurantResponseDTO updateRestaurant(Long id, RestaurantRequestDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        checkOwnerOrThrow(restaurant);

        restaurant.setName(dto.getName());
        restaurant.setAddress(dto.getAddress());
        restaurant.setType(dto.getType());

        if (dto.getOwnerId() != null) {
            User owner = userRepository.findById(dto.getOwnerId())
                    .orElseThrow(() -> new RuntimeException("Owner user not found"));
            restaurant.setOwner(owner);
        }

        return RestaurantMapper.toResponse(restaurantRepository.save(restaurant));
    }

    // Get owner info: owner only
    public UserResponseDTO getRestaurantOwner(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        checkOwnerOrThrow(restaurant);

        return UserMapper.toResponse(restaurant.getOwner());
    }

    // Delete: owner only
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        checkOwnerOrThrow(restaurant);
        restaurantRepository.deleteById(id);
    }

    // -----------------------------
    //       OWNER CHECK
    // -----------------------------
    private void checkOwnerOrThrow(Restaurant restaurant) {
        Long currentUserId = securityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new AccessDeniedException("Unauthorized: no valid user");
        }
        if (restaurant.getOwner() == null || restaurant.getOwner().getId() != currentUserId) {
            throw new AccessDeniedException("Access denied: Not your restaurant");
        }
    }
}
