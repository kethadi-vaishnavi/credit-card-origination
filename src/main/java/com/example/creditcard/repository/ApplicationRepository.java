package com.example.creditcard.repository;

import com.example.creditcard.model.CreditApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<CreditApplication, Long> {
    java.util.Optional<CreditApplication> findTopByDocumentNumberIgnoreCaseOrderByCreatedAtDesc(String documentNumber);
}
