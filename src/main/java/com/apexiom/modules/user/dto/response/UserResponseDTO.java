package com.apexiom.modules.user.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String website;
    private String logoUrl;
}
