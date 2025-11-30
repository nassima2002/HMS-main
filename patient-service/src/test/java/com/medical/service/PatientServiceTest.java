package com.medical.service;

import com.medical.dto.PatientDTO;
import com.medical.dto.PatientResponseDTO;
import com.medical.dto.PatientStatisticsDTO;
import com.medical.entity.Patient;
import com.medical.enums.BloodType;
import com.medical.enums.Gender;
import com.medical.exception.InvalidPatientDataException;
import com.medical.exception.PatientAlreadyExistsException;
import com.medical.exception.PatientNotFoundException;
import com.medical.repository.PatientRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests Unitaires pour PatientService
 *
 * Structure:
 * - CREATE: Création de patients
 * - READ: Récupération de patients
 * - UPDATE: Mise à jour de patients
 * - DELETE: Désactivation/Réactivation
 * - SEARCH: Recherche et filtrage
 * - VALIDATION: Validation des données
 * - STATISTICS: Génération de statistiques
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PatientService - Tests Unitaires")
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private PatientDTO testPatientDTO;
    private Patient testPatient;

    @BeforeEach
    void setUp() {
        // DTO de test
        testPatientDTO = new PatientDTO();
        testPatientDTO.setFirstName("Fatima");
        testPatientDTO.setLastName("Zahra");
        testPatientDTO.setEmail("fatima.zahra@email.com");
        testPatientDTO.setPhoneNumber("+212600000000");
        testPatientDTO.setCin("AB123456");
        testPatientDTO.setDateOfBirth(LocalDate.of(1990, 5, 15));
        testPatientDTO.setGender(Gender.FEMALE);
        testPatientDTO.setAddress("123 Rue Mohammed V, Casablanca");
        testPatientDTO.setEmergencyContact("+212611111111");
        testPatientDTO.setBloodType(BloodType.A_POSITIVE);
        testPatientDTO.setAllergies("Aucune");
        testPatientDTO.setMedicalHistory("Aucun antécédent");

        // Entité de test
        testPatient = new Patient();
        testPatient.setId(1L);
        testPatient.setFirstName("Fatima");
        testPatient.setLastName("Zahra");
        testPatient.setEmail("fatima.zahra@email.com");
        testPatient.setPhoneNumber("+212600000000");
        testPatient.setCin("AB123456");
        testPatient.setDateOfBirth(LocalDate.of(1990, 5, 15));
        testPatient.setGender(Gender.FEMALE);
        testPatient.setAddress("123 Rue Mohammed V, Casablanca");
        testPatient.setEmergencyContact("+212611111111");
        testPatient.setBloodType(BloodType.A_POSITIVE);
        testPatient.setAllergies("Aucune");
        testPatient.setMedicalHistory("Aucun antécédent");
        testPatient.setIsActive(true);
        testPatient.setRegistrationDate(LocalDateTime.now());
        testPatient.setLastUpdated(LocalDateTime.now());
    }

    @AfterEach
    void tearDown() {
        reset(patientRepository);
    }

    // ==================== CREATE TESTS ====================

    @Nested
    @DisplayName("📝 CREATE - Création de Patients")
    class CreatePatientTests {

        @Test
        @DisplayName("✅ Créer un patient avec données valides")
        void createPatient_WithValidData_ShouldReturnCreatedPatient() {
            // Given
            when(patientRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(patientRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(patientRepository.existsByCin(anyString())).thenReturn(false);
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

            // When
            PatientResponseDTO result = patientService.createPatient(testPatientDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFirstName()).isEqualTo("Fatima");
            assertThat(result.getEmail()).isEqualTo("fatima.zahra@email.com");
            assertThat(result.getCin()).isEqualTo("AB123456");
            assertThat(result.getIsActive()).isTrue();

            verify(patientRepository, times(1)).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ Email existe déjà - Exception")
        void createPatient_WhenEmailExists_ShouldThrowException() {
            // Given
            when(patientRepository.findByEmail(anyString())).thenReturn(Optional.of(testPatient));

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(PatientAlreadyExistsException.class)
                    .hasMessageContaining("email");

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ Téléphone existe déjà - Exception")
        void createPatient_WhenPhoneExists_ShouldThrowException() {
            // Given
            when(patientRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(patientRepository.findByPhoneNumber(anyString())).thenReturn(Optional.of(testPatient));

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(PatientAlreadyExistsException.class)
                    .hasMessageContaining("phone number");

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ CIN existe déjà - Exception")
        void createPatient_WhenCinExists_ShouldThrowException() {
            // Given
            when(patientRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(patientRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(patientRepository.existsByCin(anyString())).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(PatientAlreadyExistsException.class)
                    .hasMessageContaining("CIN");

            verify(patientRepository, never()).save(any(Patient.class));
        }
    }

    // ==================== READ TESTS ====================

    @Nested
    @DisplayName("📖 READ - Récupération de Patients")
    class ReadPatientTests {

        @Test
        @DisplayName("✅ Récupérer par ID - Patient existe")
        void getPatientById_WhenExists_ShouldReturnPatient() {
            // Given
            when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));

            // When
            PatientResponseDTO result = patientService.getPatientById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFirstName()).isEqualTo("Fatima");

            verify(patientRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("❌ Récupérer par ID - Patient non trouvé")
        void getPatientById_WhenNotExists_ShouldThrowException() {
            // Given
            when(patientRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> patientService.getPatientById(999L))
                    .isInstanceOf(PatientNotFoundException.class)
                    .hasMessageContaining("999");

            verify(patientRepository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("✅ Récupérer par CIN - Patient existe")
        void getPatientByCin_WhenExists_ShouldReturnPatient() {
            // Given
            when(patientRepository.findByCin("AB123456")).thenReturn(Optional.of(testPatient));

            // When
            PatientResponseDTO result = patientService.getPatientByCin("AB123456");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getCin()).isEqualTo("AB123456");

            verify(patientRepository, times(1)).findByCin("AB123456");
        }

        @Test
        @DisplayName("✅ Récupérer tous les patients actifs")
        void getAllPatients_ShouldReturnActivePatients() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            List<Patient> patients = Arrays.asList(testPatient);
            Page<Patient> patientPage = new PageImpl<>(patients, pageable, 1);

            when(patientRepository.findByIsActiveTrue(pageable)).thenReturn(patientPage);

            // When
            Page<PatientResponseDTO> result = patientService.getAllPatients(pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);

            verify(patientRepository, times(1)).findByIsActiveTrue(pageable);
        }
    }

    // ==================== UPDATE TESTS ====================

    @Nested
    @DisplayName("✏️ UPDATE - Mise à Jour de Patients")
    class UpdatePatientTests {

        @Test
        @DisplayName("✅ Mettre à jour un patient - Succès")
        void updatePatient_WithValidData_ShouldReturnUpdated() {
            // Given
            when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
            when(patientRepository.existsByEmailAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(patientRepository.existsByPhoneNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(patientRepository.existsByCinAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

            testPatientDTO.setFirstName("Khadija");

            // When
            PatientResponseDTO result = patientService.updatePatient(1L, testPatientDTO);

            // Then
            assertThat(result).isNotNull();
            verify(patientRepository, times(1)).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ Mettre à jour - Patient non trouvé")
        void updatePatient_WhenNotExists_ShouldThrowException() {
            // Given
            when(patientRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> patientService.updatePatient(999L, testPatientDTO))
                    .isInstanceOf(PatientNotFoundException.class);

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ Mettre à jour - Email utilisé par un autre")
        void updatePatient_WhenEmailUsedByAnother_ShouldThrowException() {
            // Given
            when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
            when(patientRepository.existsByEmailAndIdNot(anyString(), eq(1L))).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> patientService.updatePatient(1L, testPatientDTO))
                    .isInstanceOf(PatientAlreadyExistsException.class)
                    .hasMessageContaining("email");

            verify(patientRepository, never()).save(any(Patient.class));
        }
    }

    // ==================== DELETE TESTS ====================

    @Nested
    @DisplayName("🗑️ DELETE - Désactivation/Réactivation")
    class ActivationTests {

        @Test
        @DisplayName("✅ Désactiver un patient")
        void deactivatePatient_WhenExists_ShouldSetIsActiveFalse() {
            // Given
            when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

            // When
            patientService.deactivatePatient(1L);

            // Then
            verify(patientRepository, times(1)).save(argThat(patient ->
                    !patient.getIsActive()
            ));
        }

        @Test
        @DisplayName("✅ Réactiver un patient")
        void reactivatePatient_WhenExists_ShouldSetIsActiveTrue() {
            // Given
            testPatient.setIsActive(false);
            when(patientRepository.findById(1L)).thenReturn(Optional.of(testPatient));
            when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

            // When
            patientService.reactivatePatient(1L);

            // Then
            verify(patientRepository, times(1)).save(argThat(patient ->
                    patient.getIsActive()
            ));
        }

        @Test
        @DisplayName("❌ Désactiver - Patient non trouvé")
        void deactivatePatient_WhenNotExists_ShouldThrowException() {
            // Given
            when(patientRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> patientService.deactivatePatient(999L))
                    .isInstanceOf(PatientNotFoundException.class);

            verify(patientRepository, never()).save(any());
        }
    }

    // ==================== SEARCH TESTS ====================

    @Nested
    @DisplayName("🔍 SEARCH - Recherche et Filtrage")
    class SearchPatientTests {

        @Test
        @DisplayName("✅ Rechercher des patients")
        void searchPatients_WithMatchingTerm_ShouldReturnMatching() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            List<Patient> patients = Arrays.asList(testPatient);
            Page<Patient> patientPage = new PageImpl<>(patients, pageable, 1);

            when(patientRepository.searchPatients("Fatima", pageable)).thenReturn(patientPage);

            // When
            Page<PatientResponseDTO> result = patientService.searchPatients("Fatima", pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);

            verify(patientRepository, times(1)).searchPatients("Fatima", pageable);
        }

        @Test
        @DisplayName("✅ Filtrer par groupe sanguin")
        void getPatientsByBloodType_ShouldReturnMatching() {
            // Given
            when(patientRepository.findByBloodType(BloodType.A_POSITIVE))
                    .thenReturn(Arrays.asList(testPatient));

            // When
            List<PatientResponseDTO> result = patientService.getPatientsByBloodType(BloodType.A_POSITIVE);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getBloodType()).isEqualTo(BloodType.A_POSITIVE);

            verify(patientRepository, times(1)).findByBloodType(BloodType.A_POSITIVE);
        }

        @Test
        @DisplayName("📭 Recherche sans résultat")
        void searchPatients_WhenNoMatch_ShouldReturnEmpty() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Patient> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

            when(patientRepository.searchPatients("NonExistent", pageable)).thenReturn(emptyPage);

            // When
            Page<PatientResponseDTO> result = patientService.searchPatients("NonExistent", pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEmpty();
        }
    }

    // ==================== VALIDATION TESTS ====================

    @Nested
    @DisplayName("✔️ VALIDATION - Validation des Données")
    class ValidationTests {

        @Test
        @DisplayName("❌ Date de naissance future - Exception")
        void createPatient_WhenDateOfBirthInFuture_ShouldThrowException() {
            // Given
            testPatientDTO.setDateOfBirth(LocalDate.now().plusDays(1));

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(InvalidPatientDataException.class)
                    .hasMessageContaining("future");

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ Âge supérieur à 150 ans - Exception")
        void createPatient_WhenAgeOver150_ShouldThrowException() {
            // Given
            testPatientDTO.setDateOfBirth(LocalDate.now().minusYears(151));

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(InvalidPatientDataException.class)
                    .hasMessageContaining("150 years");

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ Email invalide - Exception")
        void createPatient_WithInvalidEmail_ShouldThrowException() {
            // Given
            testPatientDTO.setEmail("email-invalide");

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(InvalidPatientDataException.class)
                    .hasMessageContaining("email format");

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("❌ CIN invalide - Exception")
        void createPatient_WithInvalidCin_ShouldThrowException() {
            // Given
            testPatientDTO.setCin("123456"); // Format invalide

            // When & Then
            assertThatThrownBy(() -> patientService.createPatient(testPatientDTO))
                    .isInstanceOf(InvalidPatientDataException.class)
                    .hasMessageContaining("CIN format");

            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        @DisplayName("✅ Formats CIN valides marocains")
        void createPatient_WithValidMoroccanCins_ShouldSucceed() {
            // Test différents formats valides: 1-2 lettres + 1-6 chiffres
            String[] validCins = {"A1", "AB123456", "Z999999", "AA1"};

            for (String cin : validCins) {
                reset(patientRepository);
                testPatientDTO.setCin(cin);
                testPatientDTO.setEmail("test" + cin + "@email.com");
                testPatientDTO.setPhoneNumber("+21260000000" + cin.hashCode());

                when(patientRepository.findByEmail(anyString())).thenReturn(Optional.empty());
                when(patientRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
                when(patientRepository.existsByCin(anyString())).thenReturn(false);
                when(patientRepository.save(any(Patient.class))).thenReturn(testPatient);

                // When/Then
                assertThatCode(() -> patientService.createPatient(testPatientDTO))
                        .doesNotThrowAnyException();
            }
        }
    }

    // ==================== STATISTICS TESTS ====================

    @Nested
    @DisplayName("📊 STATISTICS - Génération de Statistiques")
    class StatisticsTests {

        @Test
        @DisplayName("✅ Obtenir les statistiques complètes")
        void getPatientStatistics_ShouldReturnCompleteStatistics() {
            // Given
            when(patientRepository.count()).thenReturn(50L);
            when(patientRepository.countByIsActiveTrue()).thenReturn(45L);
            when(patientRepository.findByRegistrationDateBetween(any(), any()))
                    .thenReturn(Arrays.asList(testPatient));
            when(patientRepository.countByBloodType(any())).thenReturn(5L);

            // When
            PatientStatisticsDTO result = patientService.getPatientStatistics();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalPatients()).isEqualTo(50L);
            assertThat(result.getActivePatients()).isEqualTo(45L);
            assertThat(result.getInactivePatients()).isEqualTo(5L);
            assertThat(result.getBloodTypeDistribution()).isNotEmpty();

            verify(patientRepository, times(1)).count();
            verify(patientRepository, times(1)).countByIsActiveTrue();
        }

        @Test
        @DisplayName("📭 Statistiques avec base de données vide")
        void getPatientStatistics_WhenNoPatients_ShouldReturnZeroStatistics() {
            // Given
            when(patientRepository.count()).thenReturn(0L);
            when(patientRepository.countByIsActiveTrue()).thenReturn(0L);
            when(patientRepository.findByRegistrationDateBetween(any(), any()))
                    .thenReturn(Collections.emptyList());
            when(patientRepository.countByBloodType(any())).thenReturn(0L);

            // When
            PatientStatisticsDTO result = patientService.getPatientStatistics();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalPatients()).isZero();
            assertThat(result.getActivePatients()).isZero();
        }
    }
}