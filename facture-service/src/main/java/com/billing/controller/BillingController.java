package com.billing.controller;
import com.billing.dto.BillingStatisticsDTO;
import com.billing.service.BillingStatisticsService;
import com.billing.dto.BillingRequestDTO;
import com.billing.dto.BillingResponseDTO;
import com.billing.entity.Billing;
import com.billing.enums.BillingStatus;
import com.billing.service.BillingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billings")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(
        origins = {"http://localhost:3000", "http://localhost:5173"},
        allowedHeaders = {"Authorization", "Content-Type", "Accept"},
        exposedHeaders = {"Authorization", "Content-Disposition"},
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT,
                RequestMethod.DELETE, RequestMethod.PATCH, RequestMethod.OPTIONS},
        allowCredentials = "true"
)
public class BillingController {

    private final BillingService billingService;


    private final BillingStatisticsService statisticsService;

    @GetMapping("/statistics")
    public ResponseEntity<BillingStatisticsDTO> getStatistics() {
        try {
            log.info("📊 ====== DÉBUT STATISTIQUES ======");

            BillingStatisticsDTO stats = statisticsService.getStatistics();

            // ✅ Logs détaillés pour déboguer
            log.info("📊 Total Invoices: {}", stats.getTotalInvoices());
            log.info("💰 Total Revenue: {}", stats.getTotalRevenue());
            log.info("💵 Revenue This Month: {}", stats.getRevenueThisMonth());
            log.info("💵 Revenue This Week: {}", stats.getRevenueThisWeek());
            log.info("💵 Revenue Today: {}", stats.getRevenueToday());
            log.info("✅ Paid: {}", stats.getPaidInvoices());
            log.info("❌ Unpaid: {}", stats.getUnpaidInvoices());
            log.info("⚠️ Partially Paid: {}", stats.getPartiallyPaidInvoices());
            log.info("🚫 Cancelled: {}", stats.getCancelledInvoices());
            log.info("📊 Payment Rate: {}%", stats.getPaymentRate());
            log.info("📈 Growth Rate: {}%", stats.getGrowthRate());
            log.info("💳 Payment Modes: {}", stats.getInvoicesByPaymentMode());
            log.info("💰 Revenue by Mode: {}", stats.getRevenueByPaymentMode());

            log.info("✅ ====== STATISTIQUES ENVOYÉES ======");

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            log.error("❌ ====== ERREUR STATISTIQUES ======", e);
            log.error("Type: {}", e.getClass().getName());
            log.error("Message: {}", e.getMessage());

            // ✅ Retourner un objet vide avec valeurs par défaut
            return ResponseEntity.ok(BillingStatisticsDTO.builder().build());
        }
    }
    /**
     * POST /api/billings - Créer une nouvelle facture
     */
    @PostMapping
    public ResponseEntity<BillingResponseDTO> createBilling(@Valid @RequestBody BillingRequestDTO request) {
        log.info("🔵 POST /api/billings - Création facture");
        log.info("  👤 Patient ID: {}", request.getPatientId());
        log.info("  👨‍⚕️ Médecin ID: {}", request.getMedecinId());
        log.info("  💰 Montant: {}", request.getAmount());

        try {
            BillingResponseDTO response = billingService.createBilling(request);
            log.info("✅ Facture créée avec ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("❌ Erreur création facture: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * GET /api/billings - Récupérer toutes les factures
     */
    @GetMapping
    public ResponseEntity<List<BillingResponseDTO>> getAllBillings() {
        log.info("🔵 GET /api/billings");
        List<BillingResponseDTO> billings = billingService.getAllBillings();
        log.info("📊 Total factures: {}", billings.size());
        return ResponseEntity.ok(billings);
    }

    /**
     * GET /api/billings/{id} - Récupérer une facture par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<BillingResponseDTO> getBillingById(@PathVariable Long id) {
        log.info("🔵 GET /api/billings/{}", id);
        BillingResponseDTO response = billingService.getBillingById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/billings/patient/{patientId} - Récupérer les factures d'un patient
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<BillingResponseDTO>> getBillingsByPatient(@PathVariable Long patientId) {
        log.info("🔵 GET /api/billings/patient/{}", patientId);
        List<BillingResponseDTO> billings = billingService.getBillingsByPatientId(patientId);
        return ResponseEntity.ok(billings);
    }

    /**
     * GET /api/billings/medecin/{medecinId} - Récupérer les factures d'un médecin
     */
    @GetMapping("/medecin/{medecinId}")
    public ResponseEntity<List<BillingResponseDTO>> getBillingsByMedecin(@PathVariable Long medecinId) {
        log.info("🔵 GET /api/billings/medecin/{}", medecinId);
        List<BillingResponseDTO> billings = billingService.getBillingsByMedecinId(medecinId);
        return ResponseEntity.ok(billings);
    }

    /**
     * GET /api/billings/status/{status} - Récupérer les factures par statut
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<BillingResponseDTO>> getBillingsByStatus(@PathVariable BillingStatus status) {
        log.info("🔵 GET /api/billings/status/{}", status);
        List<BillingResponseDTO> billings = billingService.getBillingsByStatus(status);
        return ResponseEntity.ok(billings);
    }

    /**
     * GET /api/billings/{id}/bordereau - Télécharger le bordereau PDF
     */
    @GetMapping("/{id}/bordereau")
    public ResponseEntity<InputStreamResource> downloadBordereau(@PathVariable Long id) {
        log.info("🔵 GET /api/billings/{}/bordereau - Génération bordereau PDF", id);

        try {
            // Récupérer la facture
            Billing billing = billingService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Facture non trouvée avec ID: " + id));

            // Générer le PDF
            byte[] pdfBytes = billingService.generateBordereauPdf(billing);

            // Créer l'InputStreamResource
            ByteArrayInputStream bis = new ByteArrayInputStream(pdfBytes);
            InputStreamResource resource = new InputStreamResource(bis);

            // Préparer les headers pour le téléchargement
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=Bordereau_Facture_" + id + ".pdf");
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

            log.info("✅ Bordereau PDF généré avec succès pour la facture ID: {}", id);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfBytes.length)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (Exception e) {
            log.error("❌ Erreur lors de la génération du bordereau pour la facture ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * PUT /api/billings/{id} - Mettre à jour une facture
     */
    @PutMapping("/{id}")
    public ResponseEntity<BillingResponseDTO> updateBilling(
            @PathVariable Long id,
            @Valid @RequestBody BillingRequestDTO request) {
        log.info("🔵 PUT /api/billings/{} - Modification facture", id);

        try {
            BillingResponseDTO response = billingService.updateBilling(id, request);
            log.info("✅ Facture modifiée avec succès: ID={}", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Erreur lors de la modification de la facture ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /api/billings/{id} - Supprimer une facture
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBilling(@PathVariable Long id) {
        log.info("🔵 DELETE /api/billings/{} - Suppression facture", id);

        try {
            billingService.deleteBilling(id);
            log.info("✅ Facture supprimée avec succès: ID={}", id);
            return ResponseEntity.ok().body("Facture supprimée avec succès");
        } catch (Exception e) {
            log.error("❌ Erreur lors de la suppression de la facture ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la suppression: " + e.getMessage());
        }
    }

    // <-- Ajouter cette accolade pour fermer la classe
}