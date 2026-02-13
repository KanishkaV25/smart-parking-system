package com.kanishka.parking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog extends BaseEntity {

    private String action; // PARK, EXIT, LOGIN
    private String username; // Who performed the action
    private String details; // e.g. "Vehicle ABC-123 parked at Spot A1"

}
