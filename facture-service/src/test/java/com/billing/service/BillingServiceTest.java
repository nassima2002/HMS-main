package com.billing.service;

import com.billing.dto.BillingRequestDTO;
import com.billing.dto.BillingResponseDTO;
import com.billing.entity.Billing;
import com.billing.entity.Paiement;
import com.billing.enums.BillingStatus;
import com.billing.enums.PaymentMode;
import com.billing.repository.BillingRepository;
import com.billing.repository.PaiementRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


 @ExtendWith(MockitoExtension.class)
 @DisplayName("BillingService - Tests Unitaires")
class BillingServiceTest {

    @Mock
    private BillingRepository billingRepository;

    @Mock
    private PaiementRepository paiementRepository;

    @InjectMocks
    private BillingService billingService;  // le vrai service avec les mocks injectés

    @Mock
    private BillingRequestDTO testRequestDTO;

    @Mock
    private Billing testBilling;

    @Mock
    private Paiement testPaiement;
    @BeforeEach
    void setUp() {
        // DTO de requête de test
        testRequestDTO = BillingRequestDTO.builder()
                .patientId(1L)
                .medecinId(2L)
                .rendezVousId(3L)
                .amount(500.0)
                .description("Consultation générale")
                .status(BillingStatus.PENDING)
                .paymentMode(PaymentMode.CASH)
                .build();

        // Entité de test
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

        // Paiement de test
        testPaiement = Paiement.builder()
                .billing(testBilling)
                .modePaiement(PaymentMode.CASH)
                .paymentDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
    }

        @AfterEach
    void tearDown() {
        reset(billingRepository, paiementRepository);
    }

    // ==================== CREATE TESTS ====================

    @Nested
    @DisplayName("📝 CREATE - Création de Factures")
    class CreateBillingTests {

        @Test
        @DisplayName("✅ Créer une facture PENDING - Succès")
        void createBilling_WithPendingStatus_ShouldReturnCreated() {
            // Given
            when(billingRepository.save(any(Billing.class))).thenReturn(testBilling);

            // When
            BillingResponseDTO result = billingService.createBilling(testRequestDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getPatientId()).isEqualTo(1L);
            assertThat(result.getMedecinId()).isEqualTo(2L);
            assertThat(result.getAmount()).isEqualTo(500.0);
            assertThat(result.getStatus()).isEqualTo(BillingStatus.PENDING);

            verify(billingRepository, times(1)).save(any(Billing.class));
            verify(paiementRepository, never()).save(any(Paiement.class));
        }

        @Test
        @DisplayName("✅ Créer une facture PAID - Créer paiement")
        void createBilling_WithPaidStatus_ShouldCreatePayment() {
            // Given
            testRequestDTO.setStatus(BillingStatus.PAID);
            testBilling.setStatus(BillingStatus.PAID);

            when(billingRepository.save(any(Billing.class))).thenReturn(testBilling);
            when(paiementRepository.save(any(Paiement.class))).thenReturn(testPaiement);

            // When
            BillingResponseDTO result = billingService.createBilling(testRequestDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(BillingStatus.PAID);
            assertThat(result.getPaymentMode()).isEqualTo(PaymentMode.CASH);

            verify(billingRepository, times(1)).save(any(Billing.class));
            verify(paiementRepository, times(1)).save(any(Paiement.class));
        }

        @Test
        @DisplayName("✅ Créer une facture PARTIALLY_PAID - Créer paiement")
        void createBilling_WithPartiallyPaidStatus_ShouldCreatePayment() {
            // Given
            testRequestDTO.setStatus(BillingStatus.PARTIALLY_PAID);
            testBilling.setStatus(BillingStatus.PARTIALLY_PAID);

            when(billingRepository.save(any(Billing.class))).thenReturn(testBilling);
            when(paiementRepository.save(any(Paiement.class))).thenReturn(testPaiement);

            // When
            BillingResponseDTO result = billingService.createBilling(testRequestDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(BillingStatus.PARTIALLY_PAID);

            verify(paiementRepository, times(1)).save(any(Paiement.class));
        }

        @Test
        @DisplayName("✅ Créer avec tous les modes de paiement")
        void createBilling_AllPaymentModes_ShouldSucceed() {
            // Test tous les modes de paiement
            for (PaymentMode mode : PaymentMode.values()) {
                reset(billingRepository, paiementRepository);

                testRequestDTO.setPaymentMode(mode);
                testRequestDTO.setStatus(BillingStatus.PAID);
                testBilling.setStatus(BillingStatus.PAID);

                when(billingRepository.save(any(Billing.class))).thenReturn(testBilling);
                when(paiementRepository.save(any(Paiement.class))).thenReturn(testPaiement);

                // When
                BillingResponseDTO result = billingService.createBilling(testRequestDTO);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getPaymentMode()).isEqualTo(mode);
                verify(paiementRepository, times(1)).save(any(Paiement.class));
            }
        }

        @Test
        @DisplayName("✅ Créer facture sans rendez-vous")
        void createBilling_WithoutRendezVous_ShouldSucceed() {
            // Given
            testRequestDTO.setRendezVousId(null);
            testBilling.setRendezVousId(null);

            when(billingRepository.save(any(Billing.class))).thenReturn(testBilling);

            // When
            BillingResponseDTO result = billingService.createBilling(testRequestDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRendezVousId()).isNull();
            verify(billingRepository, times(1)).save(any(Billing.class));
        }
    }

    // ==================== READ TESTS ====================

    @Nested
    @DisplayName("📖 READ - Récupération de Factures")
    class ReadBillingTests {

        @Test
        @DisplayName("✅ Récupérer par ID - Facture existe")
        void getBillingById_WhenExists_ShouldReturnBilling() {
            // Given
            when(billingRepository.findById(1L)).thenReturn(Optional.of(testBilling));
            when(paiementRepository.findByBillingId(1L)).thenReturn(Collections.emptyList());

            // When
            BillingResponseDTO result = billingService.getBillingById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getAmount()).isEqualTo(500.0);

            verify(billingRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("❌ Récupérer par ID - Facture non trouvée")
        void getBillingById_WhenNotExists_ShouldThrowException() {
            // Given
            when(billingRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> billingService.getBillingById(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("non trouvée");

            verify(billingRepository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("✅ Récupérer toutes les factures")
        void getAllBillings_ShouldReturnList() {
            // Given
            Billing billing2 = Billing.builder()
                    .id(2L)
                    .patientId(2L)
                    .amount(300.0)
                    .build();

            when(billingRepository.findAll()).thenReturn(Arrays.asList(testBilling, billing2));
            when(paiementRepository.findByBillingId(anyLong())).thenReturn(Collections.emptyList());

            // When
            List<BillingResponseDTO> result = billingService.getAllBillings();

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getId()).isEqualTo(1L);
            assertThat(result.get(1).getId()).isEqualTo(2L);

            verify(billingRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("📭 Récupérer toutes - Liste vide")
        void getAllBillings_WhenEmpty_ShouldReturnEmptyList() {
            // Given
            when(billingRepository.findAll()).thenReturn(Collections.emptyList());

            // When
            List<BillingResponseDTO> result = billingService.getAllBillings();

            // Then
            assertThat(result).isEmpty();
            verify(billingRepository, times(1)).findAll();
        }
    } // fin ReadBillingTests

} // fin BillingServiceTest
