package com.apexiom.modules.restaurant.controller;

import com.apexiom.modules.restaurant.dto.request.RestaurantRequestDTO;
import com.apexiom.modules.restaurant.dto.response.RestaurantResponseDTO;
import com.apexiom.modules.restaurant.service.RestaurantService;
import com.apexiom.modules.user.dto.response.UserResponseDTO;
import com.apexiom.modules.restaurantTable.dto.response.RestaurantTableResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "Restaurant management APIs")
public class RestaurantController {

    private final RestaurantService restaurantService;

    // ------------------ CREATE ------------------

    @Operation(summary = "Create a new restaurant")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<RestaurantResponseDTO> createRestaurant(@RequestBody RestaurantRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restaurantService.createRestaurant(dto));
    }

    // ------------------ READ ------------------

    @Operation(summary = "Get all restaurants of the authenticated user")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping
    public ResponseEntity<List<RestaurantResponseDTO>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    @Operation(summary = "Get a restaurant by ID (owner only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @Operation(summary = "Get the owner of a restaurant")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}/owner")
    public ResponseEntity<UserResponseDTO> getRestaurantOwner(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantOwner(id));
    }

    // ------------------ UPDATE ------------------

    @Operation(summary = "Update a restaurant (owner only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> updateRestaurant(@PathVariable Long id,
                                                                  @RequestBody RestaurantRequestDTO dto) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, dto));
    }

    // ------------------ DELETE ------------------

    @Operation(summary = "Delete a restaurant (owner only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    // ------------------ TABLES ------------------

    @Operation(summary = "Get private restaurant tables (owner only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<RestaurantTableResponseDTO>> getPrivateTables(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getTablesPrivate(id));
    }
}
