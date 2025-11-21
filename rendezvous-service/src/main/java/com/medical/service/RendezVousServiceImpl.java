package com.medical.service;

import com.medical.entity.RendezVous;
import com.medical.enums.StatusRendezVous;
import com.medical.repository.RendezVousRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RendezVousServiceImpl implements RendezVousService {

    private final RendezVousRepository repository;

    public RendezVousServiceImpl(RendezVousRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RendezVous> getAll() {
        System.out.println("📋 Service: Récupération de tous les rendez-vous");
        List<RendezVous> result = repository.findAll();
        System.out.println("📊 Service: " + result.size() + " rendez-vous trouvés");
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RendezVous> getById(Long id) {
        System.out.println("🔍 Service: Recherche du rendez-vous ID: " + id);
        Optional<RendezVous> result = repository.findById(id);
        if (result.isPresent()) {
            System.out.println("✅ Service: Rendez-vous trouvé");
        } else {
            System.out.println("❌ Service: Rendez-vous non trouvé");
        }
        return result;
    }

    @Override
    public RendezVous save(RendezVous rdv) {
        System.out.println("💾 Service: Sauvegarde du rendez-vous");
        System.out.println("   Patient ID: " + rdv.getIdPatient());
        System.out.println("   Médecin ID: " + rdv.getIdMedecin());
        System.out.println("   Date: " + rdv.getDateRendezVous());
        System.out.println("   Heure: " + rdv.getHeureRdv());
        System.out.println("   Motif: " + rdv.getMotif());
        System.out.println("   Statut: " + rdv.getStatus());
        System.out.println("   Type: " + rdv.getTypeRendezVous());

        if (rdv.getIdPatient() == null || rdv.getIdMedecin() == null) {
            throw new IllegalArgumentException("Patient ID et Médecin ID sont obligatoires");
        }

        try {
            RendezVous saved = repository.save(rdv);
            System.out.println("✅ Service: Rendez-vous sauvegardé avec ID: " + saved.getIdRendezVous());
            return saved;
        } catch (Exception e) {
            System.err.println("❌ Service: Erreur lors de la sauvegarde: " + e.getMessage());
            throw new RuntimeException("Erreur lors de la sauvegarde du rendez-vous", e);
        }
    }

    @Override
    public RendezVous update(Long id, RendezVous newRdv) {
        System.out.println("🔄 Service: Mise à jour du rendez-vous ID: " + id);

        return repository.findById(id)
                .map(existing -> {
                    System.out.println("   Anciennes valeurs:");
                    System.out.println("   - Date: " + existing.getDateRendezVous() + " → " + newRdv.getDateRendezVous());
                    System.out.println("   - Heure: " + existing.getHeureRdv() + " → " + newRdv.getHeureRdv());
                    System.out.println("   - Motif: " + existing.getMotif() + " → " + newRdv.getMotif());

                    existing.setDateRendezVous(newRdv.getDateRendezVous());
                    existing.setHeureRdv(newRdv.getHeureRdv());
                    existing.setIdPatient(newRdv.getIdPatient());
                    existing.setIdMedecin(newRdv.getIdMedecin());
                    existing.setMotif(newRdv.getMotif());
                    existing.setStatus(newRdv.getStatus());
                    existing.setNotes(newRdv.getNotes());
                    existing.setTypeRendezVous(newRdv.getTypeRendezVous());

                    RendezVous updated = repository.save(existing);
                    System.out.println("✅ Service: Rendez-vous mis à jour avec succès");
                    return updated;
                })
                .orElseThrow(() -> {
                    System.err.println("❌ Service: Rendez-vous non trouvé avec ID: " + id);
                    return new RuntimeException("Rendez-vous non trouvé avec l'ID: " + id);
                });
    }

    @Override
    public void delete(Long id) {
        System.out.println("🗑️ Service: Suppression physique du rendez-vous ID: " + id);

        if (!repository.existsById(id)) {
            System.err.println("❌ Service: Rendez-vous non trouvé pour suppression: " + id);
            throw new RuntimeException("Rendez-vous non trouvé avec l'ID: " + id);
        }

        try {
            repository.deleteById(id);
            System.out.println("✅ Service: Rendez-vous supprimé avec succès");
        } catch (Exception e) {
            System.err.println("❌ Service: Erreur lors de la suppression: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Impossible de supprimer le rendez-vous. Il peut être référencé dans d'autres tables.", e);
        }
    }

    @Override
    public RendezVous updateStatus(Long id, String newStatusString) {
        System.out.println("🔄 Service: Mise à jour du statut du rendez-vous ID: " + id);
        System.out.println("   Nouveau statut demandé: " + newStatusString);

        RendezVous rdv = repository.findById(id)
                .orElseThrow(() -> {
                    System.err.println("❌ Service: Rendez-vous non trouvé avec ID: " + id);
                    return new RuntimeException("Rendez-vous non trouvé avec l'ID: " + id);
                });

        System.out.println("   Statut actuel: " + rdv.getStatus());

        try {
            StatusRendezVous newStatus = StatusRendezVous.valueOf(newStatusString.toUpperCase());
            rdv.setStatus(newStatus);

            RendezVous updated = repository.save(rdv);
            System.out.println("✅ Service: Statut mis à jour de " + rdv.getStatus() + " à " + newStatus);
            return updated;

        } catch (IllegalArgumentException e) {
            System.err.println("❌ Service: Statut invalide: " + newStatusString);
            System.err.println("   Valeurs acceptées: PLANIFIE, CONFIRME, ANNULE, TERMINE");
            throw new RuntimeException("Statut invalide: " + newStatusString + ". Valeurs acceptées: PLANIFIE, CONFIRME, ANNULE, TERMINE");
        } catch (Exception e) {
            System.err.println("❌ Service: Erreur inattendue lors de la mise à jour du statut: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la mise à jour du statut", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RendezVous> getByPatient(Long patientId) {
        System.out.println("🔍 Service: Recherche des rendez-vous pour le patient ID: " + patientId);
        List<RendezVous> result = repository.findByIdPatient(patientId);
        System.out.println("📊 Service: " + result.size() + " rendez-vous trouvés pour ce patient");
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RendezVous> getByPatientAndMedecin(Long patientId, Long medecinId) {
        System.out.println("🔍 Service: getByPatientAndMedecin(patient=" + patientId + ", medecin=" + medecinId + ")");

        // Validation des paramètres
        if (patientId == null || medecinId == null) {
            System.err.println("⚠️ Service: Patient ID ou Médecin ID est null");
            return Collections.emptyList();
        }

        try {
            List<RendezVous> result = repository.findByIdPatientAndIdMedecin(patientId, medecinId);

            if (result == null) {
                System.err.println("⚠️ Service: Repository a retourné null");
                return Collections.emptyList();
            }

            System.out.println("✅ Service: Trouvé " + result.size() + " rendez-vous");

            if (!result.isEmpty()) {
                System.out.println("📋 Détails des rendez-vous:");
                result.forEach(rdv ->
                        System.out.println("  📅 RDV #" + rdv.getIdRendezVous() +
                                " - Patient:" + rdv.getIdPatient() +
                                " - Médecin:" + rdv.getIdMedecin() +
                                " - Date:" + rdv.getDateRendezVous() +
                                " - Heure:" + rdv.getHeureRdv() +
                                " - Statut:" + rdv.getStatus())
                );
            } else {
                System.out.println("⚠️ Service: Aucun rendez-vous trouvé pour cette combinaison");
            }

            return result;

        } catch (Exception e) {
            System.err.println("❌ ERREUR Service getByPatientAndMedecin: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la récupération des rendez-vous", e);
        }
    }
}