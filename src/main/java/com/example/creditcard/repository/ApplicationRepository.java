package com.example.creditcard.repository;

import com.example.creditcard.model.ApplicationStatus;
import com.example.creditcard.model.CreditApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<CreditApplication, Long> {
    boolean existsByNationalIdAndStatus(String nationalId, ApplicationStatus status);
}
