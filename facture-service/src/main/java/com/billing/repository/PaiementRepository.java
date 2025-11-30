package com.billing.repository;

import com.billing.entity.Paiement;
import com.billing.enums.PaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // Trouver les paiements d'une facture
    List<Paiement> findByBillingId(Long billingId);

    // Trouver par mode de paiement
    List<Paiement> findByModePaiement(PaymentMode mode);

    // Compter par mode de paiement
    Long countByModePaiement(PaymentMode mode);

    // Somme par mode de paiement
    @Query("SELECT COALESCE(SUM(p.billing.amount), 0.0) FROM Paiement p WHERE p.modePaiement = :mode")
    Double sumAmountByPaymentMode(@Param("mode") PaymentMode mode);

    // Paiements après une date
    List<Paiement> findByPaymentDateAfter(LocalDateTime date);

    // Paiements entre deux dates
    List<Paiement> findByPaymentDateBetween(LocalDateTime start, LocalDateTime end);
}