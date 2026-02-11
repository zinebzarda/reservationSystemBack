package com.apexiom.core.security.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    private String name;       
    private String email;      
    private String phone;      
    private String password;  
    private String address;   
    private String website;   
    private String logo;      

    // Champs restaurant
    private String restaurantName;
    private String restaurantAddress;
    private String restaurantType;
}
