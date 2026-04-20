package com.kanishka.parking.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AuditLogDTO {
    private Long id;
    private String action;
    private String username;
    private String details;
    private LocalDateTime createdAt;
}
