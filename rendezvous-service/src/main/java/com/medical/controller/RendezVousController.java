package com.medical.controller;

import com.medical.entity.RendezVous;
import com.medical.service.RendezVousService;
import com.medical.dto.AppointmentStatisticsDTO;
import com.medical.service.AppointmentStatisticsService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j  // ✅ Ajout de Lombok pour les logs
public class RendezVousController {

    private final RendezVousService service;
    private final AppointmentStatisticsService statisticsService;

    // ✅ INJECTION CORRECTE - Une seule déclaration
    public RendezVousController(RendezVousService service,
                                AppointmentStatisticsService statisticsService) {
        this.service = service;
        this.statisticsService = statisticsService;
    }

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

        log.info("🔵 GET /api/rendezvous/patient/{}/medecin/{}", patientId, medecinId);

        try {
            List<RendezVous> result = service.getByPatientAndMedecin(patientId, medecinId);
            log.info("📊 Rendez-vous trouvés: {}", result.size());

            if (result.isEmpty()) {
                log.warn("⚠️ AUCUN rendez-vous trouvé pour patient {} et médecin {}", patientId, medecinId);
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            log.error("❌ ERREUR getByPatientAndMedecin", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<RendezVous>> getAll() {
        log.info("🔵 GET /api/rendezvous");
        try {
            List<RendezVous> result = service.getAll();
            log.info("📊 Total rendez-vous: {}", result.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("❌ Erreur getAll", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<RendezVous>> getByPatient(@PathVariable Long patientId) {
        log.info("🔵 GET /api/rendezvous/patient/{}", patientId);
        try {
            List<RendezVous> result = service.getByPatient(patientId);
            log.info("📊 Rendez-vous trouvés: {}", result.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("❌ Erreur getByPatient", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<RendezVous> getById(@PathVariable Long id) {
        log.info("🔵 GET /api/rendezvous/{}", id);
        try {
            RendezVous result = service.getById(id)
                    .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé"));
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            log.error("❌ Rendez-vous non trouvé: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("❌ Erreur getById", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<RendezVous> create(@RequestBody RendezVous rdv) {
        log.info("🔵 POST /api/rendezvous");
        log.info("   Patient ID: {}", rdv.getIdPatient());
        log.info("   Médecin ID: {}", rdv.getIdMedecin());

        try {
            RendezVous saved = service.save(rdv);
            log.info("✅ Rendez-vous créé avec ID: {}", saved.getIdRendezVous());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.error("❌ Erreur création", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<RendezVous> update(@PathVariable Long id, @RequestBody RendezVous rdv) {
        log.info("🔵 PUT /api/rendezvous/{}", id);

        try {
            RendezVous updated = service.update(id, rdv);
            log.info("✅ Rendez-vous mis à jour: {}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("❌ Rendez-vous non trouvé: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("❌ Erreur mise à jour", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<RendezVous> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        log.info("🔵 PUT /api/rendezvous/{}/status", id);

        try {
            String newStatusString = body.get("status");

            if (newStatusString == null || newStatusString.isEmpty()) {
                log.error("❌ Statut manquant dans le corps de la requête");
                return ResponseEntity.badRequest().build();
            }

            RendezVous updatedRdv = service.updateStatus(id, newStatusString);
            log.info("✅ Statut RDV {} mis à jour à: {}", id, newStatusString);
            return ResponseEntity.ok(updatedRdv);

        } catch (RuntimeException e) {
            log.error("❌ Erreur RuntimeException pour RDV {}", id, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("❌ Erreur serveur lors de la mise à jour du statut", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("🔵 DELETE /api/rendezvous/{}", id);
        try {
            service.delete(id);
            log.info("✅ Rendez-vous supprimé: {}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.error("❌ Rendez-vous non trouvé: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("❌ Erreur suppression", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}