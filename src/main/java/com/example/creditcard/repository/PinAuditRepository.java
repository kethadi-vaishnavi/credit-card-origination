
package com.example.creditcard.repository;

import com.example.creditcard.model.PinAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PinAuditRepository extends JpaRepository<PinAudit, Long> {
}
