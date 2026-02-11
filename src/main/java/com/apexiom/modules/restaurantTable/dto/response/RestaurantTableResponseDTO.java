package com.apexiom.modules.restaurantTable.dto.response;

import com.apexiom.modules.restaurantTable.entity.RestaurantTable;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTableResponseDTO {
    private Long id;
    private String numTable;
    private Integer chairs;
    private String location;
    private String type;
    private Boolean reserved;
    private String time;
    private Long restaurantId;
    private Long ownerId;
}