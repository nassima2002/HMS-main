package com.billing.repository;

import com.billing.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // Spring Data JPA génère automatiquement la requête
    // SELECT * FROM payments WHERE billing_id = ?
    List<Paiement> findByBillingId(Long billingId);

    // Trouver les paiements d'une facture

    // Compter par mode de paiement
    Long countByModePaiement(PaymentMode mode);

    // Somme par mode de paiement
    @Query("SELECT COALESCE(SUM(p.billing.amount), 0.0) FROM Paiement p WHERE p.modePaiement = :mode")
    Double sumAmountByPaymentMode(@Param("mode") PaymentMode mode);

    // Paiements après une date
    List<Paiement> findByPaymentDateAfter(LocalDateTime date);
}