package com.validation.senior_test;

import com.validation.senior_test.model.Claim;
import com.validation.senior_test.model.InsuranceContract;
import com.validation.senior_test.model.InsuranceContractListErrorItem;
import com.validation.senior_test.model.InsuranceContractRequest;
import com.validation.senior_test.model.TypeError;
import com.validation.senior_test.repository.InsuranceContractRepository;
import com.validation.senior_test.service.InsuranceContractService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InsuranceContractServiceTest {

    @Autowired
    private InsuranceContractRepository repository;

    @Autowired
    private InsuranceContractService service;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void testExecuteScript_ValidClaim() {
        InsuranceContract contract = new InsuranceContract();
        contract.setNumber("C123");
        contract.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        contract.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
        contract.setTotalAmount(10000.0);

        Claim claim = new Claim();
        claim.setDescription("Car scratch");
        claim.setEventDate(LocalDateTime.of(2026, 6, 1, 12, 0));
        claim.setFinancialLoss(500.0);
        claim.setInsuranceContract(contract);

        List<Claim> claims = new ArrayList<>();
        claims.add(claim);
        contract.setClaims(claims);

        contract = repository.save(contract);

        InsuranceContractRequest request = new InsuranceContractRequest();
        request.setInsuranceContractIds(Set.of(contract.getId()));

        List<InsuranceContractListErrorItem> errors = service.executeScript(request);
        assertTrue(errors.isEmpty());
    }

    @Test
    void testExecuteScript_OutOfDateClaim_BeforeStart() {
        InsuranceContract contract = new InsuranceContract();
        contract.setNumber("C123");
        contract.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        contract.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
        contract.setTotalAmount(10000.0);

        Claim claim = new Claim();
        claim.setDescription("Pre-existing");
        claim.setEventDate(LocalDateTime.of(2025, 12, 31, 23, 59));
        claim.setFinancialLoss(500.0);
        claim.setInsuranceContract(contract);

        List<Claim> claims = new ArrayList<>();
        claims.add(claim);
        contract.setClaims(claims);

        contract = repository.save(contract);

        InsuranceContractRequest request = new InsuranceContractRequest();
        request.setInsuranceContractIds(Set.of(contract.getId()));

        List<InsuranceContractListErrorItem> errors = service.executeScript(request);
        assertEquals(1, errors.size());
        assertEquals(TypeError.OUT_OF_DATE, errors.get(0).type());
        assertEquals(String.valueOf(contract.getId()), errors.get(0).insuranceContractId());
        assertEquals(String.valueOf(contract.getClaims().get(0).getId()), errors.get(0).claimId());
    }

    @Test
    void testExecuteScript_OutOfDateClaim_AfterEnd() {
        InsuranceContract contract = new InsuranceContract();
        contract.setNumber("C123");
        contract.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        contract.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
        contract.setTotalAmount(10000.0);

        Claim claim = new Claim();
        claim.setDescription("Post-expiry");
        claim.setEventDate(LocalDateTime.of(2027, 1, 1, 0, 0));
        claim.setFinancialLoss(500.0);
        claim.setInsuranceContract(contract);

        List<Claim> claims = new ArrayList<>();
        claims.add(claim);
        contract.setClaims(claims);

        contract = repository.save(contract);

        InsuranceContractRequest request = new InsuranceContractRequest();
        request.setInsuranceContractIds(Set.of(contract.getId()));

        List<InsuranceContractListErrorItem> errors = service.executeScript(request);
        assertEquals(1, errors.size());
        assertEquals(TypeError.OUT_OF_DATE, errors.get(0).type());
    }

    @Test
    void testExecuteScript_InsufficientCoverage() {
        InsuranceContract contract = new InsuranceContract();
        contract.setNumber("C123");
        contract.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        contract.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
        contract.setTotalAmount(500.0);

        Claim claim = new Claim();
        claim.setDescription("Huge loss");
        claim.setEventDate(LocalDateTime.of(2026, 6, 1, 12, 0));
        claim.setFinancialLoss(1000.0);
        claim.setInsuranceContract(contract);

        List<Claim> claims = new ArrayList<>();
        claims.add(claim);
        contract.setClaims(claims);

        contract = repository.save(contract);

        InsuranceContractRequest request = new InsuranceContractRequest();
        request.setInsuranceContractIds(Set.of(contract.getId()));

        List<InsuranceContractListErrorItem> errors = service.executeScript(request);
        assertEquals(1, errors.size());
        assertEquals(TypeError.INSUFFICIENT_COVERAGE, errors.get(0).type());
    }

    @Test
    void testExecuteScript_MultipleErrors() {
        InsuranceContract contract = new InsuranceContract();
        contract.setNumber("C123");
        contract.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        contract.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
        contract.setTotalAmount(500.0);

        Claim claim = new Claim();
        claim.setDescription("Late and Expensive");
        claim.setEventDate(LocalDateTime.of(2027, 1, 1, 0, 0));
        claim.setFinancialLoss(1000.0);
        claim.setInsuranceContract(contract);

        List<Claim> claims = new ArrayList<>();
        claims.add(claim);
        contract.setClaims(claims);

        contract = repository.save(contract);

        InsuranceContractRequest request = new InsuranceContractRequest();
        request.setInsuranceContractIds(Set.of(contract.getId()));

        List<InsuranceContractListErrorItem> errors = service.executeScript(request);
        assertEquals(2, errors.size());
        boolean hasOutOfDate = errors.stream().anyMatch(e -> e.type() == TypeError.OUT_OF_DATE);
        boolean hasInsufficient = errors.stream().anyMatch(e -> e.type() == TypeError.INSUFFICIENT_COVERAGE);
        assertTrue(hasOutOfDate);
        assertTrue(hasInsufficient);
    }
}
