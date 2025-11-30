package com.billing.controller;

import com.billing.dto.BillingRequestDTO;
import com.billing.dto.BillingResponseDTO;
import com.billing.dto.BillingStatisticsDTO;
import com.billing.entity.Billing;
import com.billing.enums.BillingStatus;
import com.billing.enums.PaymentMode;
import com.billing.service.BillingService;
import com.billing.service.BillingStatisticsService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires PURS pour BillingController
 * Utilise Mockito sans Spring Context (RAPIDE: <1 seconde)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BillingController - Tests Unitaires (Sans Spring)")
class BillingControllerTest {

    @Mock
    private BillingService billingService;

    @Mock
    private BillingStatisticsService statisticsService;

    @InjectMocks
    private BillingController billingController;

    private BillingRequestDTO testRequestDTO;
    private BillingResponseDTO testResponseDTO;
    private Billing testBilling;

    @BeforeEach
    void setUp() {
        testRequestDTO = BillingRequestDTO.builder()
                .patientId(1L)
                .medecinId(2L)
                .rendezVousId(3L)
                .amount(500.0)
                .description("Consultation générale")
                .status(BillingStatus.PENDING)
                .paymentMode(PaymentMode.CASH)
                .build();

        testResponseDTO = BillingResponseDTO.builder()
                .id(1L)
                .patientId(1L)
                .medecinId(2L)
                .rendezVousId(3L)
                .amount(500.0)
                .description("Consultation générale")
                .status(BillingStatus.PENDING)
                .paymentMode(PaymentMode.CASH)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testBilling = Billing.builder()
                .id(1L)
                .patientId(1L)
                .medecinId(2L)
                .rendezVousId(3L)
                .amount(500.0)
                .description("Consultation générale")
                .status(BillingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @AfterEach
    void tearDown() {
        reset(billingService, statisticsService);
    }

    @Nested
    @DisplayName("📝 CREATE - Création de Factures")
    class CreateBillingTests {

        @Test
        @DisplayName("✅ Créer facture valide - Retourne CREATED (201)")
        void createBilling_WithValidData_ShouldReturnCreated() throws Exception {
            // Arrange
            when(billingService.createBilling(any(BillingRequestDTO.class)))
                    .thenReturn(testResponseDTO);

            // Act
            ResponseEntity<BillingResponseDTO> response =
                    billingController.createBilling(testRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1L, response.getBody().getId());
            assertEquals(500.0, response.getBody().getAmount());
            assertEquals(BillingStatus.PENDING, response.getBody().getStatus());

            verify(billingService, times(1)).createBilling(any(BillingRequestDTO.class));
        }

        @Test
        @DisplayName("❌ Créer facture - Service lance exception")
        void createBilling_WhenServiceThrowsException_ShouldPropagateException() throws Exception {
            // Arrange
            when(billingService.createBilling(any(BillingRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> {
                billingController.createBilling(testRequestDTO);
            });

            verify(billingService, times(1)).createBilling(any(BillingRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("📖 READ - Récupération de Factures")
    class ReadBillingTests {

        @Test
        @DisplayName("✅ Récupérer toutes les factures")
        void getAllBillings_ShouldReturnList() throws Exception {
            // Arrange
            List<BillingResponseDTO> billings = Arrays.asList(testResponseDTO);
            when(billingService.getAllBillings()).thenReturn(billings);

            // Act
            ResponseEntity<List<BillingResponseDTO>> response =
                    billingController.getAllBillings();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());

            verify(billingService, times(1)).getAllBillings();
        }

        @Test
        @DisplayName("✅ Récupérer facture par ID")
        void getBillingById_WhenExists_ShouldReturnBilling() throws Exception {
            // Arrange
            when(billingService.getBillingById(1L)).thenReturn(testResponseDTO);

            // Act
            ResponseEntity<BillingResponseDTO> response =
                    billingController.getBillingById(1L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1L, response.getBody().getId());

            verify(billingService, times(1)).getBillingById(1L);
        }

        @Test
        @DisplayName("✅ Récupérer factures par patient ID")
        void getBillingsByPatient_ShouldReturnList() throws Exception {
            // Arrange
            List<BillingResponseDTO> billings = Arrays.asList(testResponseDTO);
            when(billingService.getBillingsByPatientId(1L)).thenReturn(billings);

            // Act
            ResponseEntity<List<BillingResponseDTO>> response =
                    billingController.getBillingsByPatient(1L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());

            verify(billingService, times(1)).getBillingsByPatientId(1L);
        }

        @Test
        @DisplayName("✅ Récupérer factures par médecin ID")
        void getBillingsByMedecin_ShouldReturnList() throws Exception {
            // Arrange
            List<BillingResponseDTO> billings = Arrays.asList(testResponseDTO);
            when(billingService.getBillingsByMedecinId(2L)).thenReturn(billings);

            // Act
            ResponseEntity<List<BillingResponseDTO>> response =
                    billingController.getBillingsByMedecin(2L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());

            verify(billingService, times(1)).getBillingsByMedecinId(2L);
        }

        @Test
        @DisplayName("✅ Récupérer factures par statut")
        void getBillingsByStatus_ShouldReturnList() throws Exception {
            // Arrange
            List<BillingResponseDTO> billings = Arrays.asList(testResponseDTO);
            when(billingService.getBillingsByStatus(BillingStatus.PENDING))
                    .thenReturn(billings);

            // Act
            ResponseEntity<List<BillingResponseDTO>> response =
                    billingController.getBillingsByStatus(BillingStatus.PENDING);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());

            verify(billingService, times(1)).getBillingsByStatus(BillingStatus.PENDING);
        }
    }

    @Nested
    @DisplayName("🔄 UPDATE - Modification de Factures")
    class UpdateBillingTests {

        @Test
        @DisplayName("✅ Modifier facture valide")
        void updateBilling_WithValidData_ShouldReturnOk() throws Exception {
            // Arrange
            testResponseDTO.setAmount(600.0);
            when(billingService.updateBilling(eq(1L), any(BillingRequestDTO.class)))
                    .thenReturn(testResponseDTO);

            // Act
            ResponseEntity<BillingResponseDTO> response =
                    billingController.updateBilling(1L, testRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(600.0, response.getBody().getAmount());

            verify(billingService, times(1)).updateBilling(eq(1L), any(BillingRequestDTO.class));
        }

        @Test
        @DisplayName("❌ Modifier facture - Service lance exception")
        void updateBilling_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
            // Arrange
            when(billingService.updateBilling(eq(1L), any(BillingRequestDTO.class)))
                    .thenThrow(new RuntimeException("Update failed"));

            // Act
            ResponseEntity<BillingResponseDTO> response =
                    billingController.updateBilling(1L, testRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

            verify(billingService, times(1)).updateBilling(eq(1L), any(BillingRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("🗑️ DELETE - Suppression de Factures")
    class DeleteBillingTests {

        @Test
        @DisplayName("✅ Supprimer facture existante")
        void deleteBilling_WhenExists_ShouldReturnOk() throws Exception {
            // Arrange
            doNothing().when(billingService).deleteBilling(1L);

            // Act
            ResponseEntity<?> response = billingController.deleteBilling(1L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Facture supprimée avec succès", response.getBody());

            verify(billingService, times(1)).deleteBilling(1L);
        }

        @Test
        @DisplayName("❌ Supprimer facture - Service lance exception")
        void deleteBilling_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
            // Arrange
            doThrow(new RuntimeException("Delete failed")).when(billingService).deleteBilling(1L);

            // Act
            ResponseEntity<?> response = billingController.deleteBilling(1L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().toString().contains("Erreur lors de la suppression"));

            verify(billingService, times(1)).deleteBilling(1L);
        }
    }

    @Nested
    @DisplayName("📊 STATISTICS - Statistiques")
    class StatisticsTests {

        @Test
        @DisplayName("✅ Récupérer statistiques")
        void getStatistics_ShouldReturnStats() throws Exception {
            // Arrange
            Map<String, Long> invoicesByMode = new HashMap<>();
            invoicesByMode.put("CASH", 50L);
            invoicesByMode.put("CARD", 30L);

            Map<String, Double> revenueByMode = new HashMap<>();
            revenueByMode.put("CASH", 25000.0);
            revenueByMode.put("CARD", 15000.0);

            BillingStatisticsDTO stats = BillingStatisticsDTO.builder()
                    .totalInvoices(100L)
                    .totalRevenue(50000.0)
                    .totalPaid(40000.0)
                    .totalUnpaid(10000.0)
                    .paymentRate(80.0)
                    .invoicesByPaymentMode(invoicesByMode)
                    .revenueByPaymentMode(revenueByMode)
                    .build();

            when(statisticsService.getStatistics()).thenReturn(stats);

            // Act
            ResponseEntity<BillingStatisticsDTO> response =
                    billingController.getStatistics();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(100L, response.getBody().getTotalInvoices());
            assertEquals(50000.0, response.getBody().getTotalRevenue());

            verify(statisticsService, times(1)).getStatistics();
        }

        @Test
        @DisplayName("❌ Statistiques - Service lance exception - Retourne stats vides")
        void getStatistics_WhenServiceThrowsException_ShouldReturnEmptyStats() throws Exception {
            // Arrange
            when(statisticsService.getStatistics())
                    .thenThrow(new RuntimeException("Database error"));

            // Act
            ResponseEntity<BillingStatisticsDTO> response =
                    billingController.getStatistics();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());

            verify(statisticsService, times(1)).getStatistics();
        }
    }

    @Nested
    @DisplayName("📄 PDF - Génération Bordereaux")
    class PdfGenerationTests {

        @Test
        @DisplayName("✅ Télécharger bordereau PDF")
        void downloadBordereau_WhenExists_ShouldReturnPdf() throws Exception {
            // Arrange
            byte[] pdfContent = "PDF Content Mock".getBytes();
            when(billingService.findById(1L)).thenReturn(Optional.of(testBilling));
            when(billingService.generateBordereauPdf(any(Billing.class)))
                    .thenReturn(pdfContent);

            // Act
            ResponseEntity<InputStreamResource> response =
                    billingController.downloadBordereau(1L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
            assertTrue(response.getHeaders().getContentDisposition().toString()
                    .contains("Bordereau_Facture_1.pdf"));

            verify(billingService, times(1)).findById(1L);
            verify(billingService, times(1)).generateBordereauPdf(any(Billing.class));
        }

        @Test
        @DisplayName("❌ Télécharger bordereau - Facture inexistante")
        void downloadBordereau_WhenNotFound_ShouldReturnInternalServerError() throws Exception {
            // Arrange
            when(billingService.findById(999L)).thenReturn(Optional.empty());

            // Act
            ResponseEntity<InputStreamResource> response =
                    billingController.downloadBordereau(999L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

            verify(billingService, times(1)).findById(999L);
            verify(billingService, never()).generateBordereauPdf(any(Billing.class));
        }

        @Test
        @DisplayName("❌ Télécharger bordereau - Erreur génération PDF")
        void downloadBordereau_WhenPdfGenerationFails_ShouldReturnInternalServerError() throws Exception {
            // Arrange
            when(billingService.findById(1L)).thenReturn(Optional.of(testBilling));
            when(billingService.generateBordereauPdf(any(Billing.class)))
                    .thenThrow(new RuntimeException("PDF generation failed"));

            // Act
            ResponseEntity<InputStreamResource> response =
                    billingController.downloadBordereau(1L);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

            verify(billingService, times(1)).findById(1L);
            verify(billingService, times(1)).generateBordereauPdf(any(Billing.class));
        }
    }
}