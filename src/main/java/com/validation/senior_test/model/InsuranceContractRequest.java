package com.validation.senior_test.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceContractRequest {
    private Set<Long> insuranceContractIds;
}
