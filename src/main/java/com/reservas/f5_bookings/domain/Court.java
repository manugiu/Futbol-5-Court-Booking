package com.reservas.f5_bookings.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "courts")
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    private CourtType courtType;

    private boolean indoor;

    @Column(name = "price_per_hour", nullable = false)
    private BigDecimal pricePerHour;

    @Builder.Default
    private boolean active = true;

}

