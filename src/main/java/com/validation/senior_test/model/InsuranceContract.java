package com.validation.senior_test.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String number;

    @ManyToOne
    private Customer customer;

    private Double totalAmount;
    private LocalDateTime startDate;

    private LocalDateTime endDate;

    @OneToMany(mappedBy = "insuranceContract", cascade = CascadeType.ALL)
    private List<Claim> claims;


}