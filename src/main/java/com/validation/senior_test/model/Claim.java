package com.validation.senior_test.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private LocalDateTime eventDate;
    private Double financialLoss;

    @ManyToOne
    @JoinColumn(name = "insurance_contract_id")
    private InsuranceContract insuranceContract;
}
