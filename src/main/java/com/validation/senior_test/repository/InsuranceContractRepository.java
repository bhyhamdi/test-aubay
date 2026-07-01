package com.validation.senior_test.repository;

import com.validation.senior_test.model.InsuranceContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceContractRepository extends JpaRepository<InsuranceContract, Long> {
}
