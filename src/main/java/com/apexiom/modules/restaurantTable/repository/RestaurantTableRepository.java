package com.apexiom.modules.restaurantTable.repository;

import com.apexiom.modules.restaurantTable.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantId(Long restaurantId);
    List<RestaurantTable> findByOwnerId(Long ownerId);
    List<RestaurantTable> findByRestaurantIdAndReservedFalse(Long restaurantId);
    List<RestaurantTable> findByOwnerIdAndReservedFalse(Long ownerId);
}

