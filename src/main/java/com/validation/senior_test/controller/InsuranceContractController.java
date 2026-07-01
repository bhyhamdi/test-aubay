package com.validation.senior_test.controller;

import com.validation.senior_test.model.InsuranceContractListErrorItem;
import com.validation.senior_test.model.InsuranceContractRequest;
import com.validation.senior_test.service.InsuranceContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class InsuranceContractController {

    private final InsuranceContractService insuranceContractService;

    @PostMapping("/validate")
    public List<InsuranceContractListErrorItem> executeScript(@RequestBody InsuranceContractRequest request) {
        return insuranceContractService.executeScript(request);
    }
}
