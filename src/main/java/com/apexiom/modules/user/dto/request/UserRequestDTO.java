package com.apexiom.modules.user.dto.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class UserRequestDTO {
    private String name;
    private String email;
    private String phone;
    private String address;
    private String website;
    private String password;

    // Infos restaurant
    private String restaurantName;
    private String restaurantAddress;
    private String restaurantType;
}

