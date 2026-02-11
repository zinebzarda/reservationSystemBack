package com.apexiom.modules.restaurant.repository;

import com.apexiom.modules.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    boolean existsByIdAndOwner_Id(Long restaurantId, Long ownerId);
}
