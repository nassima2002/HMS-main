package com.billing.repository;

import com.billing.entity.Billing;
import com.billing.enums.BillingStatus;
import com.billing.enums.PaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {

    // ========================
    // REQUÊTES DE BASE
    // ========================
    List<Billing> findByPatientId(Long patientId);
    List<Billing> findByMedecinId(Long medecinId);
    List<Billing> findByRendezVousId(Long rendezVousId);
    List<Billing> findByPatientIdAndStatus(Long patientId, BillingStatus status);
    List<Billing> findByStatus(BillingStatus status);
    Long countByStatus(BillingStatus status);

    // ========================
    // REQUÊTES POUR STATISTIQUES - MONTANTS
    // ========================

    // ✅ Somme de tous les montants
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b")
    Double sumAllAmounts();

    // ✅ Somme des montants après une date
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.createdAt >= :date")
    Double sumAmountByCreatedAtAfter(@Param("date") LocalDateTime date);

    // ✅ Somme des montants entre deux dates
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.createdAt BETWEEN :startDate AND :endDate")
    Double sumAmountByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    // ✅ Somme des montants par statut
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.status = :status")
    Double sumAmountByStatus(@Param("status") BillingStatus status);

    // ✅ AJOUT: Somme par mode de paiement
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.paymentMode = :paymentMode")
    Double sumAmountByPaymentMode(@Param("paymentMode") PaymentMode paymentMode);

    // ✅ AJOUT: Somme des montants impayés (UNPAID)
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE b.status = 'UNPAID'")
    Double sumUnpaidAmount();

    // ========================
    // REQUÊTES POUR STATISTIQUES - COMPTAGES
    // ========================

    // ✅ Comptage des factures après une date
    @Query("SELECT COUNT(b) FROM Billing b WHERE b.createdAt >= :date")
    Long countByCreatedAtAfter(@Param("date") LocalDateTime date);

    // ✅ Comptage des factures entre deux dates
    @Query("SELECT COUNT(b) FROM Billing b WHERE b.createdAt BETWEEN :startDate AND :endDate")
    Long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                 @Param("endDate") LocalDateTime endDate);

    // ✅ AJOUT: Comptage par mode de paiement
    Long countByPaymentMode(PaymentMode paymentMode);

    // ========================
    // REQUÊTES POUR PÉRIODES SPÉCIFIQUES
    // ========================

    // ✅ Factures créées aujourd'hui
    @Query("SELECT b FROM Billing b WHERE DATE(b.createdAt) = CURRENT_DATE")
    List<Billing> findTodayBillings();

    // ✅ Factures de cette semaine
    @Query("SELECT b FROM Billing b WHERE WEEK(b.createdAt) = WEEK(CURRENT_DATE) AND YEAR(b.createdAt) = YEAR(CURRENT_DATE)")
    List<Billing> findThisWeekBillings();

    // ✅ Factures de ce mois
    @Query("SELECT b FROM Billing b WHERE MONTH(b.createdAt) = MONTH(CURRENT_DATE) AND YEAR(b.createdAt) = YEAR(CURRENT_DATE)")
    List<Billing> findThisMonthBillings();

    // ✅ AJOUT: Comptage des factures d'aujourd'hui
    @Query("SELECT COUNT(b) FROM Billing b WHERE DATE(b.createdAt) = CURRENT_DATE")
    Long countTodayBillings();

    // ✅ AJOUT: Montant total d'aujourd'hui
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE DATE(b.createdAt) = CURRENT_DATE")
    Double sumTodayAmount();

    // ✅ AJOUT: Montant total de cette semaine
    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Billing b WHERE WEEK(b.createdAt) = WEEK(CURRENT_DATE) AND YEAR(b.createdAt) = YEAR(CURRENT_DATE)")
    Double sumThisWeekAmount();
}