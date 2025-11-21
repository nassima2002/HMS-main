package com.billing.service;

import com.billing.dto.BillingRequestDTO;
import com.billing.dto.BillingResponseDTO;
import com.billing.entity.Billing;
import com.billing.entity.Paiement;
import com.billing.enums.BillingStatus;
import com.billing.enums.PaymentMode;
import com.billing.repository.BillingRepository;
import com.billing.repository.PaiementRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillingService {

    private final BillingRepository billingRepository;
    private final PaiementRepository paiementRepository;

    @Transactional
    public BillingResponseDTO createBilling(BillingRequestDTO request) {
        log.info("💰 Création d'une nouvelle facture pour patient ID: {}", request.getPatientId());

        Billing billing = Billing.builder()
                .patientId(request.getPatientId())
                .medecinId(request.getMedecinId())
                .rendezVousId(request.getRendezVousId())
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(request.getStatus())
                .build();

        Billing savedBilling = billingRepository.save(billing);
        log.info("✅ Facture créée avec ID: {}", savedBilling.getId());

        if (request.getStatus() == BillingStatus.PAID ||
                request.getStatus() == BillingStatus.PARTIALLY_PAID) {

            Paiement paiement = Paiement.builder()
                    .billing(savedBilling)
                    .modePaiement(request.getPaymentMode())
                    .build();

            paiementRepository.save(paiement);
            log.info("✅ Paiement créé pour la facture ID: {} avec mode: {}",
                    savedBilling.getId(), request.getPaymentMode());
        }

        return mapToResponse(savedBilling, request.getPaymentMode());
    }

    public BillingResponseDTO getBillingById(Long id) {
        log.info("🔍 Recherche facture ID: {}", id);
        Billing billing = billingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec ID: " + id));

        List<Paiement> paiements = paiementRepository.findByBillingId(id);
        var paymentMode = paiements.isEmpty() ? null : paiements.get(0).getModePaiement();

        return mapToResponse(billing, paymentMode);
    }

    public List<BillingResponseDTO> getAllBillings() {
        log.info("📋 Récupération de toutes les factures");
        return billingRepository.findAll()
                .stream()
                .map(billing -> {
                    List<Paiement> paiements = paiementRepository.findByBillingId(billing.getId());
                    var paymentMode = paiements.isEmpty() ? null : paiements.get(0).getModePaiement();
                    return mapToResponse(billing, paymentMode);
                })
                .collect(Collectors.toList());
    }

    public List<BillingResponseDTO> getBillingsByPatientId(Long patientId) {
        log.info("🔍 Recherche factures pour patient ID: {}", patientId);
        return billingRepository.findByPatientId(patientId)
                .stream()
                .map(billing -> {
                    List<Paiement> paiements = paiementRepository.findByBillingId(billing.getId());
                    var paymentMode = paiements.isEmpty() ? null : paiements.get(0).getModePaiement();
                    return mapToResponse(billing, paymentMode);
                })
                .collect(Collectors.toList());
    }

    public List<BillingResponseDTO> getBillingsByMedecinId(Long medecinId) {
        log.info("🔍 Recherche factures pour médecin ID: {}", medecinId);
        return billingRepository.findByMedecinId(medecinId)
                .stream()
                .map(billing -> {
                    List<Paiement> paiements = paiementRepository.findByBillingId(billing.getId());
                    var paymentMode = paiements.isEmpty() ? null : paiements.get(0).getModePaiement();
                    return mapToResponse(billing, paymentMode);
                })
                .collect(Collectors.toList());
    }

    public List<BillingResponseDTO> getBillingsByStatus(BillingStatus status) {
        log.info("🔍 Recherche factures avec statut: {}", status);
        return billingRepository.findByStatus(status)
                .stream()
                .map(billing -> {
                    List<Paiement> paiements = paiementRepository.findByBillingId(billing.getId());
                    var paymentMode = paiements.isEmpty() ? null : paiements.get(0).getModePaiement();
                    return mapToResponse(billing, paymentMode);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public BillingResponseDTO updateBilling(Long id, BillingRequestDTO request) {
        log.info("📝 Mise à jour facture ID: {}", id);

        Billing billing = billingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec ID: " + id));

        billing.setAmount(request.getAmount());
        billing.setDescription(request.getDescription());
        billing.setStatus(request.getStatus());

        Billing updated = billingRepository.save(billing);

        List<Paiement> paiements = paiementRepository.findByBillingId(id);
        if (!paiements.isEmpty()) {
            Paiement paiement = paiements.get(0);
            paiement.setModePaiement(request.getPaymentMode());
            paiementRepository.save(paiement);
        } else if (request.getStatus() == BillingStatus.PAID ||
                request.getStatus() == BillingStatus.PARTIALLY_PAID) {
            Paiement paiement = Paiement.builder()
                    .billing(updated)
                    .modePaiement(request.getPaymentMode())
                    .build();
            paiementRepository.save(paiement);
        }

        log.info("✅ Facture mise à jour avec succès - ID: {}", id);
        return mapToResponse(updated, request.getPaymentMode());
    }

    @Transactional
    public void deleteBilling(Long id) {
        log.info("🗑️ Suppression facture ID: {}", id);
        if (!billingRepository.existsById(id)) {
            throw new RuntimeException("Facture non trouvée avec ID: " + id);
        }
        billingRepository.deleteById(id);
        log.info("✅ Facture supprimée avec succès - ID: {}", id);
    }

    public Map<String, Object> getStatistics() {
        log.info("📊 Service: Calcul des statistiques");

        List<Billing> allBillings = billingRepository.findAll();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBillings", allBillings.size());
        stats.put("totalAmount", allBillings.stream().mapToDouble(Billing::getAmount).sum());

        // ✅ CORRECTION: Utiliser PENDING au lieu de UNPAID
        stats.put("paidCount", allBillings.stream()
                .filter(b -> b.getStatus() == BillingStatus.PAID)
                .count());
        stats.put("pendingCount", allBillings.stream()
                .filter(b -> b.getStatus() == BillingStatus.PENDING)
                .count());
        stats.put("paidAmount", allBillings.stream()
                .filter(b -> b.getStatus() == BillingStatus.PAID)
                .mapToDouble(Billing::getAmount)
                .sum());
        stats.put("pendingAmount", allBillings.stream()
                .filter(b -> b.getStatus() == BillingStatus.PENDING)
                .mapToDouble(Billing::getAmount)
                .sum());

        log.info("✅ Statistiques calculées: {} factures", stats.get("totalBillings"));
        return stats;
    }

    public Optional<Billing> findById(Long id) {
        log.info("🔍 Service: Recherche facture ID: {}", id);
        return billingRepository.findById(id);
    }

    // ============ GÉNÉRATION PDF BORDEREAU ============

    public byte[] generateBordereauPdf(Billing billing) throws Exception {
        log.info("📄 Service: Génération PDF bordereau pour facture ID: {}", billing.getId());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
            Font subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY);

            Paragraph title = new Paragraph("BORDEREAU DE FACTURE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            Paragraph subtitle = new Paragraph("MediConnect - Système de Gestion Hospitalière", normalFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            com.itextpdf.text.pdf.draw.LineSeparator line = new com.itextpdf.text.pdf.draw.LineSeparator();
            line.setLineColor(BaseColor.GRAY);
            document.add(new Chunk(line));
            document.add(Chunk.NEWLINE);

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(10);
            infoTable.setSpacingAfter(20);
            infoTable.setWidths(new float[]{1, 2});

            addStyledTableRow(infoTable, "N° Facture:", "#" + billing.getId(), subHeaderFont, boldFont, BaseColor.LIGHT_GRAY);

            String date = billing.getCreatedAt() != null
                    ? billing.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    : LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            addStyledTableRow(infoTable, "Date d'émission:", date, subHeaderFont, normalFont, null);

            String statusLabel = getStatusLabel(billing.getStatus());
            BaseColor statusColor = getStatusColor(billing.getStatus());
            addStyledTableRow(infoTable, "Statut:", statusLabel, subHeaderFont, boldFont, statusColor);

            document.add(infoTable);

            document.add(new Paragraph("Détails de la Transaction", headerFont));
            document.add(Chunk.NEWLINE);

            PdfPTable detailsTable = new PdfPTable(2);
            detailsTable.setWidthPercentage(100);
            detailsTable.setSpacingAfter(20);
            detailsTable.setWidths(new float[]{1, 2});

            addTableRow(detailsTable, "Patient ID:", String.valueOf(billing.getPatientId()), subHeaderFont, normalFont);
            addTableRow(detailsTable, "Médecin ID:", "Dr. " + billing.getMedecinId(), subHeaderFont, normalFont);

            if (billing.getRendezVousId() != null) {
                addTableRow(detailsTable, "Rendez-vous ID:", "#" + billing.getRendezVousId(), subHeaderFont, normalFont);
            }

            document.add(detailsTable);

            if (billing.getDescription() != null && !billing.getDescription().isEmpty()) {
                document.add(new Paragraph("Description des Services", headerFont));
                document.add(Chunk.NEWLINE);

                Paragraph description = new Paragraph(billing.getDescription(), normalFont);
                description.setAlignment(Element.ALIGN_JUSTIFIED);

                PdfPTable descTable = new PdfPTable(1);
                descTable.setWidthPercentage(100);
                PdfPCell descCell = new PdfPCell(description);
                descCell.setPadding(10);
                descCell.setBackgroundColor(new BaseColor(245, 245, 245));
                descCell.setBorder(Rectangle.BOX);
                descCell.setBorderColor(BaseColor.LIGHT_GRAY);
                descTable.addCell(descCell);

                document.add(descTable);
                document.add(Chunk.NEWLINE);
            }

            document.add(Chunk.NEWLINE);

            PdfPTable amountTable = new PdfPTable(2);
            amountTable.setWidthPercentage(100);
            amountTable.setSpacingBefore(20);
            amountTable.setWidths(new float[]{2, 1});

            PdfPCell labelCell = new PdfPCell(new Phrase("MONTANT TOTAL", headerFont));
            labelCell.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
            labelCell.setBorderWidth(2);
            labelCell.setBorderColor(new BaseColor(0, 102, 204));
            labelCell.setPadding(15);
            labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            labelCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            labelCell.setBackgroundColor(new BaseColor(230, 240, 255));

            Font amountFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new BaseColor(0, 102, 204));
            PdfPCell amountCell = new PdfPCell(new Phrase(String.format("%.2f MAD", billing.getAmount()), amountFont));
            amountCell.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
            amountCell.setBorderWidth(2);
            amountCell.setBorderColor(new BaseColor(0, 102, 204));
            amountCell.setPadding(15);
            amountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            amountCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            amountCell.setBackgroundColor(new BaseColor(230, 240, 255));

            amountTable.addCell(labelCell);
            amountTable.addCell(amountCell);
            document.add(amountTable);

            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            document.add(new Chunk(line));

            Paragraph footer = new Paragraph(
                    "Ce bordereau est généré automatiquement par le système MediConnect.\n" +
                            "Pour toute question, veuillez contacter le service administratif.\n" +
                            "Email: contact@mediconnect.ma | Tél: +212 5XX-XXXXXX",
                    smallFont
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(10);
            document.add(footer);

            Paragraph generatedDate = new Paragraph(
                    "Généré le " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")),
                    smallFont
            );
            generatedDate.setAlignment(Element.ALIGN_CENTER);
            generatedDate.setSpacingBefore(5);
            document.add(generatedDate);

            log.info("✅ PDF généré avec succès ({} bytes)", baos.size());

        } catch (Exception e) {
            log.error("❌ Erreur lors de la génération du PDF", e);
            throw new Exception("Erreur lors de la génération du bordereau PDF", e);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }

        return baos.toByteArray();
    }

    // ============ MÉTHODES UTILITAIRES ============

    private void addTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(8);
        labelCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(8);
        valueCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addStyledTableRow(PdfPTable table, String label, String value,
                                   Font labelFont, Font valueFont, BaseColor bgColor) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(10);
        labelCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (bgColor != null) {
            labelCell.setBackgroundColor(bgColor);
        }

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(10);
        valueCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (bgColor != null) {
            valueCell.setBackgroundColor(bgColor);
        }

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private String getStatusLabel(BillingStatus status) {
        if (status == null) return "Non défini";

        // ✅ Utiliser getDisplayName() de l'enum
        return status.getDisplayName();
    }

    private BaseColor getStatusColor(BillingStatus status) {
        if (status == null) return BaseColor.LIGHT_GRAY;

        switch (status) {
            case PAID:
                return new BaseColor(200, 255, 200); // Vert
            case PENDING:
                return new BaseColor(255, 240, 200); // Orange clair
            case PARTIALLY_PAID:
                return new BaseColor(255, 255, 200); // Jaune
            case OVERDUE:
                return new BaseColor(255, 200, 200); // Rouge clair
            case CANCELLED:
                return new BaseColor(220, 220, 220); // Gris
            default:
                return BaseColor.LIGHT_GRAY;
        }
    }

    private BillingResponseDTO mapToResponse(Billing billing, PaymentMode paymentMode) {
        return BillingResponseDTO.builder()
                .id(billing.getId())
                .patientId(billing.getPatientId())
                .medecinId(billing.getMedecinId())
                .rendezVousId(billing.getRendezVousId())
                .amount(billing.getAmount())
                .description(billing.getDescription())
                .status(billing.getStatus())
                .paymentMode(paymentMode)
                .createdAt(billing.getCreatedAt())
                .updatedAt(billing.getUpdatedAt())
                .build();
    }
}