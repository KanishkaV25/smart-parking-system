package com.kanishka.parking.dto;

import com.kanishka.parking.model.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminUserRoleRequest {
    @NotNull(message = "Role is required")
    private Role role;
}
