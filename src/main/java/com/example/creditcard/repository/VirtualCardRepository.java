package com.example.creditcard.repository;

import com.example.creditcard.model.VirtualCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VirtualCardRepository extends JpaRepository<VirtualCard, Long> {
    java.util.Optional<VirtualCard> findByCardNumber(String cardNumber);
}
