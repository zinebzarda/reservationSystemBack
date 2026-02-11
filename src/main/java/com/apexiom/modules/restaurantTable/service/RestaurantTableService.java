package com.apexiom.modules.restaurantTable.service;

import com.apexiom.modules.restaurantTable.dto.request.RestaurantTableRequestDTO;
import com.apexiom.modules.restaurantTable.dto.response.RestaurantTableResponseDTO;
import com.apexiom.modules.restaurantTable.entity.RestaurantTable;
import com.apexiom.modules.restaurantTable.mapper.RestaurantTableMapper;
import com.apexiom.modules.restaurantTable.repository.RestaurantTableRepository;
import com.apexiom.modules.restaurant.entity.Restaurant;
import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantTableService {

    private final RestaurantTableRepository tableRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public List<RestaurantTableResponseDTO> getAllTables() {
        User currentUser = getCurrentUser();
        return tableRepository.findByOwnerId(currentUser.getId()).stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantTableResponseDTO> getTablesByRestaurant(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantTableResponseDTO> getTablesByLocation(String location) {
        User currentUser = getCurrentUser();
        return tableRepository.findByOwnerId(currentUser.getId()).stream()
                .filter(t -> Objects.equals(t.getLocation(), location))
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantTableResponseDTO> getTablesForCurrentRestaurant() {
        User currentUser = getCurrentUser();
        Restaurant restaurant = currentUser.getRestaurant();
        if (restaurant == null) {
            throw new IllegalArgumentException("User does not have a restaurant");
        }
        return tableRepository.findByRestaurantId(restaurant.getId()).stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantTableResponseDTO> getAvailableTablesForCurrentRestaurant() {
        User currentUser = getCurrentUser();
        Restaurant restaurant = currentUser.getRestaurant();
        if (restaurant == null) {
            throw new IllegalArgumentException("User does not have a restaurant");
        }
        return tableRepository.findByRestaurantIdAndReservedFalse(restaurant.getId()).stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantTableResponseDTO> getAvailableTables() {
        User currentUser = getCurrentUser();
        return tableRepository.findByOwnerIdAndReservedFalse(currentUser.getId()).stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }

    public RestaurantTableResponseDTO getTableById(Long id) {
        User currentUser = getCurrentUser();
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Table not found with id: " + id));

        if (table.getOwner() == null || !Objects.equals(table.getOwner().getId(), currentUser.getId())) {
            throw new SecurityException("Access denied: Table does not belong to you");
        }

        return RestaurantTableMapper.toResponse(table);
    }

    @Transactional
    public RestaurantTableResponseDTO createTable(RestaurantTableRequestDTO requestDTO) {
        User currentUser = getCurrentUser();
        Restaurant restaurant = currentUser.getRestaurant();
        if (restaurant == null) {
            throw new IllegalArgumentException("User does not have a restaurant");
        }

        RestaurantTable table = RestaurantTableMapper.toEntity(requestDTO, restaurant, currentUser);
        RestaurantTable savedTable = tableRepository.save(table);
        return RestaurantTableMapper.toResponse(savedTable);
    }

    @Transactional
    public RestaurantTableResponseDTO updateTable(Long id, RestaurantTableRequestDTO requestDTO) {
        User currentUser = getCurrentUser();
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Table not found with id: " + id));

        if (table.getOwner() == null || !Objects.equals(table.getOwner().getId(), currentUser.getId())) {
            throw new SecurityException("Access denied: Table does not belong to you");
        }

        // Vérifie si le restaurant a changé
        Long currentRestaurantId = table.getRestaurant() != null ? table.getRestaurant().getId() : null;
        if (!Objects.equals(currentRestaurantId, requestDTO.getRestaurantId())) {
            Restaurant newRestaurant = currentUser.getRestaurant();
            if (!Objects.equals(newRestaurant.getId(), requestDTO.getRestaurantId())) {
                throw new SecurityException("Access denied: Cannot assign table to another restaurant");
            }
            table.setRestaurant(newRestaurant);
        }

        RestaurantTableMapper.updateEntityFromDTO(table, requestDTO);
        RestaurantTable updatedTable = tableRepository.save(table);
        return RestaurantTableMapper.toResponse(updatedTable);
    }

    @Transactional
    public void deleteTable(Long id) {
        User currentUser = getCurrentUser();
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Table not found with id: " + id));

        if (table.getOwner() == null || !Objects.equals(table.getOwner().getId(), currentUser.getId())) {
            throw new SecurityException("Access denied: Table does not belong to you");
        }

        tableRepository.deleteById(id);
    }


    public List<RestaurantTableResponseDTO> getAvailableTablesByRestaurantPublic(
            Long restaurantId
    ) {
        return tableRepository
                .findByRestaurantIdAndReservedFalse(restaurantId)
                .stream()
                .map(RestaurantTableMapper::toResponse)
                .collect(Collectors.toList());
    }
}
