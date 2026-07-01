package com.validation.senior_test.model;

import lombok.Builder;

@Builder
public record InsuranceContractListErrorItem

       (TypeError type, String insuranceContractId, String claimId) {
}
