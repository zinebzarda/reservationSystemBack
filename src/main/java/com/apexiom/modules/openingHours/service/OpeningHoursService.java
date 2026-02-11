package com.apexiom.modules.openingHours.service;

import com.apexiom.modules.openingHours.dto.request.OpeningHoursRequestDTO;
import com.apexiom.modules.openingHours.dto.response.OpeningHoursResponseDTO;
import com.apexiom.modules.openingHours.entity.OpeningHours;
import com.apexiom.modules.openingHours.mapper.OpeningHoursMapper;
import com.apexiom.modules.openingHours.repository.OpeningHoursRepository;
import com.apexiom.modules.restaurant.entity.Restaurant;
import com.apexiom.modules.restaurant.repository.RestaurantRepository;
import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OpeningHoursService {

    private final OpeningHoursRepository openingHoursRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<OpeningHoursResponseDTO> getAllOpeningHours() {
        User currentUser = getCurrentUser();
        if (currentUser.getRestaurant() == null) {
            throw new RuntimeException("User does not have a restaurant");
        }
        return openingHoursRepository.findByRestaurantId(currentUser.getRestaurant().getId()).stream()
                .map(OpeningHoursMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<OpeningHoursResponseDTO> getOpeningHoursByRestaurant(Long restaurantId) {
        User currentUser = getCurrentUser();
        if (currentUser.getRestaurant() == null || !Long.valueOf(currentUser.getRestaurant().getId()).equals(restaurantId)) {
            throw new RuntimeException("Access denied: Restaurant does not belong to you");
        }
        return openingHoursRepository.findByRestaurantId(restaurantId).stream()
                .map(OpeningHoursMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<OpeningHoursResponseDTO> getOpeningHoursByDay(String dayOfWeek) {
        User currentUser = getCurrentUser();
        if (currentUser.getRestaurant() == null) {
            throw new RuntimeException("User does not have a restaurant");
        }
        return openingHoursRepository.findByRestaurantIdAndDayOfWeek(currentUser.getRestaurant().getId(), dayOfWeek).stream()
                .map(OpeningHoursMapper::toResponse)
                .collect(Collectors.toList());
    }

    public OpeningHoursResponseDTO getOpeningHoursById(Long id) {
        User currentUser = getCurrentUser();
        OpeningHours openingHours = openingHoursRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Opening hours not found with id: " + id));
        
        if (currentUser.getRestaurant() == null || 
            openingHours.getRestaurant() == null || 
            !Long.valueOf(openingHours.getRestaurant().getId()).equals(currentUser.getRestaurant().getId())) {
            throw new RuntimeException("Access denied: Opening hours does not belong to your restaurant");
        }
        
        return OpeningHoursMapper.toResponse(openingHours);
    }

    @Transactional
    public OpeningHoursResponseDTO createOpeningHours(OpeningHoursRequestDTO requestDTO) {
        User currentUser = getCurrentUser();
        if (currentUser.getRestaurant() == null) {
            throw new RuntimeException("User does not have a restaurant");
        }
        
        Restaurant restaurant = restaurantRepository.findById(requestDTO.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found with id: " + requestDTO.getRestaurantId()));
        
        if (!Long.valueOf(restaurant.getId()).equals(currentUser.getRestaurant().getId())) {
            throw new RuntimeException("Access denied: Restaurant does not belong to you");
        }

        // Check for overlapping time slots
        if (openingHoursRepository.existsByRestaurantIdAndDayOfWeekAndStartTimeAndEndTime(
                requestDTO.getRestaurantId(), 
                requestDTO.getDayOfWeek(), 
                requestDTO.getStartTime(), 
                requestDTO.getEndTime())) {
            throw new RuntimeException("Opening hours already exist for this time slot");
        }

        // Validate time range
        if (requestDTO.getStartTime().isAfter(requestDTO.getEndTime())) {
            throw new RuntimeException("Start time cannot be after end time");
        }

        OpeningHours openingHours = OpeningHoursMapper.toEntity(requestDTO, restaurant);
        OpeningHours savedOpeningHours = openingHoursRepository.save(openingHours);
        return OpeningHoursMapper.toResponse(savedOpeningHours);
    }

    @Transactional
    public OpeningHoursResponseDTO updateOpeningHours(Long id, OpeningHoursRequestDTO requestDTO) {
        User currentUser = getCurrentUser();
        OpeningHours openingHours = openingHoursRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Opening hours not found with id: " + id));
        
        if (currentUser.getRestaurant() == null || 
            openingHours.getRestaurant() == null || 
            !Long.valueOf(openingHours.getRestaurant().getId()).equals(currentUser.getRestaurant().getId())) {
            throw new RuntimeException("Access denied: Opening hours does not belong to your restaurant");
        }

        // Validate time range
        if (requestDTO.getStartTime().isAfter(requestDTO.getEndTime())) {
            throw new RuntimeException("Start time cannot be after end time");
        }

        OpeningHoursMapper.updateEntityFromDTO(openingHours, requestDTO);
        OpeningHours updatedOpeningHours = openingHoursRepository.save(openingHours);
        return OpeningHoursMapper.toResponse(updatedOpeningHours);
    }

    @Transactional
    public void deleteOpeningHours(Long id) {
        User currentUser = getCurrentUser();
        OpeningHours openingHours = openingHoursRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Opening hours not found with id: " + id));
        
        if (currentUser.getRestaurant() == null || 
            openingHours.getRestaurant() == null || 
            !Long.valueOf(openingHours.getRestaurant().getId()).equals(currentUser.getRestaurant().getId())) {
            throw new RuntimeException("Access denied: Opening hours does not belong to your restaurant");
        }
        
        openingHoursRepository.deleteById(id);
    }

    public boolean isRestaurantOpenAt(Long restaurantId, String dayOfWeek, LocalTime time) {
        User currentUser = getCurrentUser();
        if (currentUser.getRestaurant() == null || !Long.valueOf(currentUser.getRestaurant().getId()).equals(restaurantId)) {
            throw new RuntimeException("Access denied: Restaurant does not belong to you");
        }
        
        List<OpeningHours> openHours = openingHoursRepository.findOpenHoursAtTime(restaurantId, dayOfWeek, time);
        return !openHours.isEmpty();
    }

    public List<OpeningHoursResponseDTO> getOpenHoursForDay(Long restaurantId, String dayOfWeek) {
        User currentUser = getCurrentUser();
        if (currentUser.getRestaurant() == null || !Long.valueOf(currentUser.getRestaurant().getId()).equals(restaurantId)) {
            throw new RuntimeException("Access denied: Restaurant does not belong to you");
        }
        
        return openingHoursRepository.findOpenHoursForDay(restaurantId, dayOfWeek).stream()
                .map(OpeningHoursMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Public method for external guests to check if restaurant is open
    public boolean isRestaurantOpenAtPublic(Long restaurantId, String dayOfWeek, LocalTime time) {
        List<OpeningHours> openHours = openingHoursRepository.findOpenHoursAtTime(restaurantId, dayOfWeek, time);
        return !openHours.isEmpty();
    }

    // Public method for external guests to get opening hours for a day
    public List<OpeningHoursResponseDTO> getOpenHoursForDayPublic(Long restaurantId, String dayOfWeek) {
        return openingHoursRepository.findOpenHoursForDay(restaurantId, dayOfWeek).stream()
                .map(OpeningHoursMapper::toResponse)
                .collect(Collectors.toList());
    }
}
