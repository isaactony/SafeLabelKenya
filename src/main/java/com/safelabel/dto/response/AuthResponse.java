package com.safelabel.dto.response;

import com.safelabel.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private String token;
    
    private String type = "Bearer";
    
    private Long id;
    
    private String email;
    
    private String firstName;
    
    private String lastName;
    
    private UserRole role;
}

