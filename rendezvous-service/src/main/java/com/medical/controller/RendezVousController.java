package com.medical.controller;

import com.medical.entity.RendezVous;
import com.medical.service.RendezVousService;
import com.medical.dto.AppointmentStatisticsDTO;
import com.medical.service.AppointmentStatisticsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rendezvous")
@CrossOrigin(
        origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"},
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT,
                RequestMethod.DELETE, RequestMethod.PATCH, RequestMethod.OPTIONS},
        allowCredentials = "true",
        maxAge = 3600
)
public class RendezVousController {

    private final RendezVousService service;

    public RendezVousController(RendezVousService service) {
        this.service = service;
    }

    private final AppointmentStatisticsService statisticsService;

    @GetMapping("/statistics")
    public ResponseEntity<AppointmentStatisticsDTO> getStatistics() {
        try {
            log.info("📊 Requête GET /api/rendezvous/statistics");
            AppointmentStatisticsDTO stats = statisticsService.getStatistics();
            log.info("✅ Statistiques retournées avec succès");
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("❌ Erreur endpoint statistics", e);
            // Retourner des stats vides avec code 200 plutôt qu'une erreur 500
            return ResponseEntity.ok(AppointmentStatisticsDTO.builder().build());
        }
    }

    @GetMapping("/patient/{patientId}/medecin/{medecinId}")
    public ResponseEntity<List<RendezVous>> getByPatientAndMedecin(
            @PathVariable Long patientId,
            @PathVariable Long medecinId) {

        System.out.println("🔵 GET /api/rendezvous/patient/" + patientId + "/medecin/" + medecinId);
        System.out.println("🔍 Recherche rendez-vous pour:");
        System.out.println("   👤 Patient ID: " + patientId);
        System.out.println("   👨‍⚕️ Médecin ID: " + medecinId);

        try {
            List<RendezVous> result = service.getByPatientAndMedecin(patientId, medecinId);
            System.out.println("📊 Rendez-vous trouvés: " + result.size());

            if (result.isEmpty()) {
                System.out.println("⚠️ AUCUN rendez-vous trouvé pour patient " + patientId + " et médecin " + medecinId);
            } else {
                System.out.println("✅ Rendez-vous trouvés:");
                result.forEach(rdv ->
                        System.out.println("  📅 RDV #" + rdv.getIdRendezVous() +
                                " | Patient: " + rdv.getIdPatient() +
                                " | Médecin: " + rdv.getIdMedecin() +
                                " | Date: " + rdv.getDateRendezVous() +
                                " | Heure: " + rdv.getHeureRdv() +
                                " | Statut: " + rdv.getStatus())
                );
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            System.err.println("❌ ERREUR getByPatientAndMedecin: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @GetMapping
    public ResponseEntity<List<RendezVous>> getAll() {
        System.out.println("🔵 GET /api/rendezvous");
        try {
            List<RendezVous> result = service.getAll();
            System.out.println("📊 Total rendez-vous: " + result.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("❌ Erreur getAll: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<RendezVous>> getByPatient(@PathVariable Long patientId) {
        System.out.println("🔵 GET /api/rendezvous/patient/" + patientId);
        try {
            List<RendezVous> result = service.getByPatient(patientId);
            System.out.println("📊 Rendez-vous trouvés: " + result.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("❌ Erreur getByPatient: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<RendezVous> getById(@PathVariable Long id) {
        System.out.println("🔵 GET /api/rendezvous/" + id);
        try {
            RendezVous result = service.getById(id)
                    .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé"));
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            System.err.println("❌ Rendez-vous non trouvé: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            System.err.println("❌ Erreur getById: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<RendezVous> create(@RequestBody RendezVous rdv) {
        System.out.println("🔵 POST /api/rendezvous");
        System.out.println("   Patient ID: " + rdv.getIdPatient());
        System.out.println("   Médecin ID: " + rdv.getIdMedecin());
        System.out.println("   Date: " + rdv.getDateRendezVous());
        System.out.println("   Heure: " + rdv.getHeureRdv());
        System.out.println("   Motif: " + rdv.getMotif());

        try {
            RendezVous saved = service.save(rdv);
            System.out.println("✅ Rendez-vous créé avec ID: " + saved.getIdRendezVous());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            System.err.println("❌ Erreur création: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<RendezVous> update(@PathVariable Long id, @RequestBody RendezVous rdv) {
        System.out.println("🔵 PUT /api/rendezvous/" + id);
        System.out.println("   Nouvelles données:");
        System.out.println("   - Date: " + rdv.getDateRendezVous());
        System.out.println("   - Heure: " + rdv.getHeureRdv());
        System.out.println("   - Motif: " + rdv.getMotif());
        System.out.println("   - Statut: " + rdv.getStatus());

        try {
            RendezVous updated = service.update(id, rdv);
            System.out.println("✅ Rendez-vous mis à jour: " + id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            System.err.println("❌ Rendez-vous non trouvé: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            System.err.println("❌ Erreur mise à jour: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * ENDPOINT POUR LA SUPPRESSION LOGIQUE (ANNULATION)
     * Utilise PUT pour mettre à jour le statut du RDV à 'ANNULE'.
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<RendezVous> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        System.out.println("🔵 PUT /api/rendezvous/" + id + "/status");
        System.out.println("   Body reçu: " + body);

        try {
            String newStatusString = body.get("status");

            if (newStatusString == null || newStatusString.isEmpty()) {
                System.err.println("❌ Statut manquant dans le corps de la requête");
                return ResponseEntity.badRequest().build();
            }

            System.out.println("   Nouveau statut: " + newStatusString);

            RendezVous updatedRdv = service.updateStatus(id, newStatusString);

            System.out.println("✅ Statut RDV " + id + " mis à jour à: " + newStatusString);
            return ResponseEntity.ok(updatedRdv);

        } catch (RuntimeException e) {
            System.err.println("❌ Erreur RuntimeException pour RDV " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        } catch (Exception e) {
            System.err.println("❌ Erreur serveur lors de la mise à jour du statut: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint DELETE - Suppression physique (déconseillée en production)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        System.out.println("🔵 DELETE /api/rendezvous/" + id);
        try {
            service.delete(id);
            System.out.println("✅ Rendez-vous supprimé: " + id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            System.err.println("❌ Rendez-vous non trouvé: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            System.err.println("❌ Erreur suppression: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}