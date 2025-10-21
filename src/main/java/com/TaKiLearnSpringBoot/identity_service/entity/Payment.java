package com.TaKiLearnSpringBoot.identity_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;
    @ManyToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;

    private String paymentMethod; // Cash, Card, E-Wallet, etc.
    private double paymentAmount;
    private String status; // success / failed
}
