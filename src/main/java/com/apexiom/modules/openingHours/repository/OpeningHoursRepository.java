package com.apexiom.modules.openingHours.repository;

import com.apexiom.modules.openingHours.entity.OpeningHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalTime;
import java.util.List;

public interface OpeningHoursRepository extends JpaRepository<OpeningHours, Long> {
    
    List<OpeningHours> findByRestaurantId(Long restaurantId);
    
    List<OpeningHours> findByRestaurantIdAndDayOfWeek(Long restaurantId, String dayOfWeek);
    

    @Query("SELECT oh FROM OpeningHours oh WHERE oh.restaurant.id = :restaurantId AND oh.dayOfWeek = :dayOfWeek AND oh.isOpen = true AND oh.startTime <= :time AND oh.endTime >= :time")
    List<OpeningHours> findOpenHoursAtTime(@Param("restaurantId") Long restaurantId, 
                                         @Param("dayOfWeek") String dayOfWeek, 
                                         @Param("time") LocalTime time);
    
    @Query("SELECT oh FROM OpeningHours oh WHERE oh.restaurant.id = :restaurantId AND oh.dayOfWeek = :dayOfWeek AND oh.isOpen = true ORDER BY oh.startTime")
    List<OpeningHours> findOpenHoursForDay(@Param("restaurantId") Long restaurantId, 
                                         @Param("dayOfWeek") String dayOfWeek);
    
    boolean existsByRestaurantIdAndDayOfWeekAndStartTimeAndEndTime(Long restaurantId, String dayOfWeek, LocalTime startTime, LocalTime endTime);
}
