package com.apexiom.modules.restaurantTable.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTableRequestDTO {

    @NotBlank(message = "Table name is required")
    private String numTable;

    @NotNull(message = "Number of chairs is required")
    @Min(value = 2, message = "Minimum 2 chairs")
    @Max(value = 10, message = "Maximum 10 chairs")
    private Integer chairs;

    @NotBlank(message = "Location is required")
    private String location; // "indoors" or "outdoors"

    private String type; // "vip" or null

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
}