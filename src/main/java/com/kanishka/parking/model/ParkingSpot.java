package com.kanishka.parking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parking_spots", 
       indexes = {
           @Index(name = "idx_spot_status_type", columnList = "status,type"),
           @Index(name = "idx_spot_number", columnList = "spotNumber")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpot extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String spotNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpotStatus status;
}
