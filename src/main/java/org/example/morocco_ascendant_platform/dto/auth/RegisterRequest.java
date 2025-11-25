package org.example.morocco_ascendant_platform.dto.auth;

import lombok.Data;
import org.example.morocco_ascendant_platform.enums.Role;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Role role; // Default role can be MEMBER, or specified by admin
}
