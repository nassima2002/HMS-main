package com.medical.repository;

import com.medical.entity.RendezVous;
import com.medical.enums.StatusRendezVous;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    // Récupérer les rendez-vous par patient
    List<RendezVous> findByIdPatient(Long patientId);

    // Récupérer les rendez-vous par patient et médecin
    List<RendezVous> findByIdPatientAndIdMedecin(Long patientId, Long medecinId);



    Long countByDateRendezVousBetween(LocalDate start, LocalDate end);



    // Compter par date (String)
    Long countByDateRendezVous(String date);

    // Compter par statut
    Long countByStatus(StatusRendezVous status);

    // Trouver par date
    List<RendezVous> findByDateRendezVous(String date);

    // Trouver par patient et médecin
    List<RendezVous> findByIdPatientAndIdMedecin(Long patientId, Long medecinId);

    // ✅ QUERIES PERSONNALISÉES POUR PÉRIODES (car date est String)
    @Query("SELECT COUNT(r) FROM RendezVous r WHERE r.dateRendezVous >= :startDate AND r.dateRendezVous <= :endDate")
    Long countByDateRendezVousBetween(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
