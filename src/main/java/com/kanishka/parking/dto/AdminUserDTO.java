package com.kanishka.parking.dto;

import com.kanishka.parking.model.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminUserDTO {
    private Long id;
    private String username;
    private Role role;
    private boolean enabled;
}
