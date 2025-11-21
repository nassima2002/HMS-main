package com.billing.repository;

import com.billing.entity.Billing;
import com.billing.enums.BillingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {
    List<Billing> findByPatientId(Long patientId);
    List<Billing> findByMedecinId(Long medecinId);
    List<Billing> findByRendezVousId(Long rendezVousId);
    List<Billing> findByPatientIdAndStatus(Long patientId, BillingStatus status);
    List<Billing> findByStatus(BillingStatus status);

//    @Query("SELECT SUM(b.amount) FROM Billing b")
//    BigDecimal sumAllAmounts();
//
//    @Query("SELECT SUM(b.amount) FROM Billing b WHERE b.createdAt >= :date")
//    BigDecimal sumAmountByCreatedAtAfter(@Param("date") LocalDateTime date);

//    @Query("SELECT SUM(b.amount) FROM Billing b WHERE b.createdAt BETWEEN :start AND :end")
//    BigDecimal sumAmountByCreatedAtBetween(
//            @Param("start") LocalDateTime start,
//            @Param("end") LocalDateTime end
//    );

//    @Query("SELECT SUM(b.amount) FROM Billing b WHERE b.status = :status")
//    BigDecimal sumAmountByStatus(@Param("status") Billing.BillingStatus status);
//
//    Long countByStatus(Billing.BillingStatus status);

    //
    // Somme totale de tous les montants
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b")
    Double sumAllAmounts();

    // Somme par période (après une date)
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.createdAt >= :date")
    Double sumAmountByCreatedAtAfter(@Param("date") LocalDateTime date);

    // Somme entre deux dates
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.createdAt BETWEEN :start AND :end")
    Double sumAmountByCreatedAtBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // Somme par statut
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.status = :status")
    Double sumAmountByStatus(@Param("status") BillingStatus status);

    // Compter par statut
    Long countByStatus(BillingStatus status);

    // Trouver par patient
    List<Billing> findByPatientId(Long patientId);

    // Trouver par médecin
    List<Billing> findByMedecinId(Long medecinId);

    // Trouver par rendez-vous
    List<Billing> findByRendezVousId(Long rendezVousId);

}