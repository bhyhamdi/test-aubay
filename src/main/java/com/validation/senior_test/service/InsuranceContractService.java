package com.validation.senior_test.service;

import com.validation.senior_test.model.InsuranceContract;
import com.validation.senior_test.model.InsuranceContractListErrorItem;
import com.validation.senior_test.model.InsuranceContractRequest;
import com.validation.senior_test.model.TypeError;
import com.validation.senior_test.repository.InsuranceContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InsuranceContractService {

    private final InsuranceContractRepository insuranceContractRepository;

    public List<InsuranceContractListErrorItem> executeScript(InsuranceContractRequest request) {
        List<InsuranceContractListErrorItem> errors = new ArrayList<>();

        if (request == null || request.getInsuranceContractIds() == null) {
            return errors;
        }

        List<InsuranceContract> contracts = insuranceContractRepository.findAllById(request.getInsuranceContractIds());

        for (InsuranceContract contract : contracts) {
            if (contract.getClaims() == null) {
                continue;
            }
            contract.getClaims().forEach(claim -> {
                // Rule 1: OUT_OF_DATE
                // eventDate is outside [startDate, endDate]
                boolean isOutOfDate = false;
                if (claim.getEventDate() != null) {
                    if (contract.getStartDate() != null && claim.getEventDate().isBefore(contract.getStartDate())) {
                        isOutOfDate = true;
                    }
                    if (contract.getEndDate() != null && claim.getEventDate().isAfter(contract.getEndDate())) {
                        isOutOfDate = true;
                    }
                }

                if (isOutOfDate) {
                    errors.add(InsuranceContractListErrorItem.builder()
                            .type(TypeError.OUT_OF_DATE)
                            .insuranceContractId(String.valueOf(contract.getId()))
                            .claimId(String.valueOf(claim.getId()))
                            .build());
                }

                // Rule 2: INSUFFICIENT_COVERAGE
                // financialLoss exceeds totalAmount
                boolean isInsufficientCoverage = false;
                if (claim.getFinancialLoss() != null && contract.getTotalAmount() != null) {
                    if (claim.getFinancialLoss() > contract.getTotalAmount()) {
                        isInsufficientCoverage = true;
                    }
                }

                if (isInsufficientCoverage) {
                    errors.add(InsuranceContractListErrorItem.builder()
                            .type(TypeError.INSUFFICIENT_COVERAGE)
                            .insuranceContractId(String.valueOf(contract.getId()))
                            .claimId(String.valueOf(claim.getId()))
                            .build());
                }
            });
        }

        return errors;
    }
}
