package com.kanishka.parking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicles",
       indexes = {
           @Index(name = "idx_license_plate", columnList = "licensePlate")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type;
}
