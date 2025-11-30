package com.medical.repository;

import com.medical.entity.RendezVous;
import com.medical.enums.StatusRendezVous;
import com.medical.enums.TypeRendezVous;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    // ========================
    // REQUÊTES DE BASE
    // ========================
    List<RendezVous> findByIdPatient(Long patientId);
    List<RendezVous> findByIdMedecin(Long medecinId);
    List<RendezVous> findByStatus(StatusRendezVous status);
    List<RendezVous> findByTypeRendezVous(TypeRendezVous type);

    // ✅ CORRECTION: Recherche par patient ET médecin
    @Query("SELECT r FROM RendezVous r WHERE r.idPatient = :patientId AND r.idMedecin = :medecinId")
    List<RendezVous> findByPatientAndMedecin(@Param("patientId") Long patientId,
                                             @Param("medecinId") Long medecinId);

    // ========================
    // REQUÊTES POUR STATISTIQUES
    // ========================

    // ✅ Comptage par statut
    Long countByStatus(StatusRendezVous status);

    // ✅ Comptage par type
    Long countByTypeRendezVous(TypeRendezVous type);

    // ✅ RDV d'aujourd'hui (dateRendezVous est un String au format "yyyy-MM-dd")
    @Query("SELECT COUNT(r) FROM RendezVous r WHERE r.dateRendezVous = :today")
    Long countByDateRendezVous(@Param("today") String today);

    // ✅ RDV entre deux dates (inclusive)
    @Query("SELECT COUNT(r) FROM RendezVous r WHERE r.dateRendezVous BETWEEN :startDate AND :endDate")
    Long countByDateRendezVousBetween(@Param("startDate") String startDate,
                                      @Param("endDate") String endDate);

    // ✅ RDV après une certaine date
    @Query("SELECT COUNT(r) FROM RendezVous r WHERE r.dateRendezVous >= :date")
    Long countByDateRendezVousAfter(@Param("date") String date);

    // ✅ RDV par date
    @Query("SELECT r FROM RendezVous r WHERE r.dateRendezVous = :date")
    List<RendezVous> findByDateRendezVous(@Param("date") String date);

    // ✅ RDV entre deux dates
    @Query("SELECT r FROM RendezVous r WHERE r.dateRendezVous BETWEEN :startDate AND :endDate ORDER BY r.dateRendezVous, r.heureRdv")
    List<RendezVous> findByDateRendezVousBetween(@Param("startDate") String startDate,
                                                 @Param("endDate") String endDate);
}