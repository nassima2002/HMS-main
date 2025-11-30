package com.doctors.service;

import com.doctors.dto.DoctorDTO;
import com.doctors.dto.DoctorResponseDTO;
import com.doctors.dto.DoctorStatisticsDTO;
import com.doctors.entity.Doctor;
import com.doctors.enums.Gender;
import com.doctors.exception.DoctorAlreadyExistsException;
import com.doctors.exception.DoctorNotFoundException;
import com.doctors.exception.InvalidDoctorDataException;
import com.doctors.repository.DoctorRepository;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("Doctor Service - Tests Unitaires")
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorService doctorService;

    private DoctorDTO testDoctorDTO;
    private Doctor testDoctor;

    @BeforeEach
    void setUp() {
        // DTO de test
        testDoctorDTO = new DoctorDTO();
        testDoctorDTO.setFirstName("Ahmed");
        testDoctorDTO.setLastName("Benali");
        testDoctorDTO.setGender(Gender.MALE);
        testDoctorDTO.setDateOfBirth(LocalDate.of(1980, 5, 15));
        testDoctorDTO.setPhoneNumber("+212600000000");
        testDoctorDTO.setProfessionalEmail("dr.benali@hospital.ma");
        testDoctorDTO.setRegistrationNumber("MED-2024-001");
        testDoctorDTO.setSpecialization("Cardiologie");

        // Entité de test
        testDoctor = new Doctor();
        testDoctor.setId(1L);
        testDoctor.setFirstName("Ahmed");
        testDoctor.setLastName("Benali");
        testDoctor.setGender(Gender.MALE);
        testDoctor.setDateOfBirth(LocalDate.of(1980, 5, 15));
        testDoctor.setPhoneNumber("+212600000000");
        testDoctor.setProfessionalEmail("dr.benali@hospital.ma");
        testDoctor.setRegistrationNumber("MED-2024-001");
        testDoctor.setSpecialization("Cardiologie");
        testDoctor.setIsActive(true);
        testDoctor.setCreatedAt(LocalDateTime.now());
        testDoctor.setUpdatedAt(LocalDateTime.now());
    }

    @AfterEach
    void tearDown() {
        // Nettoyage après chaque test
        reset(doctorRepository);
    }

    // ==================== CREATE TESTS ====================

    @Nested
    @DisplayName("Tests de Création de Médecin")
    class CreateDoctorTests {

        @Test
        @DisplayName("Créer un médecin - Succès")
        void createDoctor_WithValidData_ShouldReturnCreatedDoctor() {
            // Given
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            DoctorResponseDTO result = doctorService.createDoctor(testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFirstName()).isEqualTo("Ahmed");
            assertThat(result.getLastName()).isEqualTo("Benali");
            assertThat(result.getProfessionalEmail()).isEqualTo("dr.benali@hospital.ma");
            assertThat(result.getSpecialization()).isEqualTo("Cardiologie");
            assertThat(result.getIsActive()).isTrue();

            // Verify
            verify(doctorRepository, times(1)).findByProfessionalEmail("dr.benali@hospital.ma");
            verify(doctorRepository, times(1)).findByPhoneNumber("+212600000000");
            verify(doctorRepository, times(1)).findByRegistrationNumber("MED-2024-001");
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer un médecin - Email existe déjà")
        void createDoctor_WhenEmailExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findByProfessionalEmail(anyString()))
                    .thenReturn(Optional.of(testDoctor));

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(DoctorAlreadyExistsException.class)
                    .hasMessageContaining("email")
                    .hasMessageContaining("dr.benali@hospital.ma");

            verify(doctorRepository, times(1)).findByProfessionalEmail(anyString());
            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer un médecin - Téléphone existe déjà")
        void createDoctor_WhenPhoneExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.of(testDoctor));

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(DoctorAlreadyExistsException.class)
                    .hasMessageContaining("phone number")
                    .hasMessageContaining("+212600000000");

            verify(doctorRepository, times(1)).findByPhoneNumber(anyString());
            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer un médecin - Numéro d'enregistrement existe")
        void createDoctor_WhenRegistrationNumberExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.of(testDoctor));

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(DoctorAlreadyExistsException.class)
                    .hasMessageContaining("registration number")
                    .hasMessageContaining("MED-2024-001");

            verify(doctorRepository, times(1)).findByRegistrationNumber(anyString());
            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer un médecin - Date de naissance future")
        void createDoctor_WhenDateOfBirthInFuture_ShouldThrowException() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().plusDays(1));

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(InvalidDoctorDataException.class)
                    .hasMessageContaining("Date of birth cannot be in the future");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer un médecin - Âge supérieur à 100 ans")
        void createDoctor_WhenAgeOver100Years_ShouldThrowException() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().minusYears(101));

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(InvalidDoctorDataException.class)
                    .hasMessageContaining("age cannot exceed 100 years");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer un médecin - Âge limite (100 ans) accepté")
        void createDoctor_WhenAgeExactly100Years_ShouldSucceed() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().minusYears(100));
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            DoctorResponseDTO result = doctorService.createDoctor(testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }
    }

    // ==================== GET BY ID TESTS ====================

    @Nested
    @DisplayName("Tests de Récupération par ID")
    class GetDoctorByIdTests {

        @Test
        @DisplayName("Récupérer un médecin par ID - Succès")
        void getDoctorById_WhenExists_ShouldReturnDoctor() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));

            // When
            DoctorResponseDTO result = doctorService.getDoctorById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFirstName()).isEqualTo("Ahmed");
            assertThat(result.getLastName()).isEqualTo("Benali");
            assertThat(result.getSpecialization()).isEqualTo("Cardiologie");

            verify(doctorRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Récupérer un médecin par ID - Non trouvé")
        void getDoctorById_WhenNotExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> doctorService.getDoctorById(999L))
                    .isInstanceOf(DoctorNotFoundException.class)
                    .hasMessageContaining("Doctor not found with ID: 999");

            verify(doctorRepository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("Récupérer un médecin par ID null")
        void getDoctorById_WhenIdIsNull_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(null)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> doctorService.getDoctorById(null))
                    .isInstanceOf(DoctorNotFoundException.class);

            verify(doctorRepository, times(1)).findById(null);
        }
    }

    // ==================== GET ALL TESTS ====================

    @Nested
    @DisplayName("Tests de Récupération de Tous les Médecins")
    class GetAllDoctorsTests {

        @Test
        @DisplayName("Récupérer tous les médecins actifs - Avec résultats")
        void getAllDoctors_WhenDoctorsExist_ShouldReturnPageOfDoctors() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Doctor doctor2 = new Doctor();
            doctor2.setId(2L);
            doctor2.setFirstName("Fatima");
            doctor2.setLastName("Zahra");
            doctor2.setIsActive(true);

            List<Doctor> doctors = Arrays.asList(testDoctor, doctor2);
            Page<Doctor> doctorPage = new PageImpl<>(doctors, pageable, 2);

            when(doctorRepository.findByIsActiveTrue(pageable)).thenReturn(doctorPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.getAllDoctors(pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(2);
            assertThat(result.getTotalElements()).isEqualTo(2);
            assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Ahmed");
            assertThat(result.getContent().get(1).getFirstName()).isEqualTo("Fatima");

            verify(doctorRepository, times(1)).findByIsActiveTrue(pageable);
        }

        @Test
        @DisplayName("Récupérer tous les médecins - Liste vide")
        void getAllDoctors_WhenNoDoctors_ShouldReturnEmptyPage() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

            when(doctorRepository.findByIsActiveTrue(pageable)).thenReturn(emptyPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.getAllDoctors(pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();

            verify(doctorRepository, times(1)).findByIsActiveTrue(pageable);
        }
    }

    // ==================== SEARCH TESTS ====================

    @Nested
    @DisplayName("Tests de Recherche de Médecins")
    class SearchDoctorsTests {

        @Test
        @DisplayName("Rechercher des médecins - Résultats trouvés")
        void searchDoctors_WithMatchingTerm_ShouldReturnMatchingDoctors() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            List<Doctor> doctors = Arrays.asList(testDoctor);
            Page<Doctor> doctorPage = new PageImpl<>(doctors, pageable, 1);

            when(doctorRepository.searchDoctors("Ahmed", pageable)).thenReturn(doctorPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.searchDoctors("Ahmed", pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Ahmed");

            verify(doctorRepository, times(1)).searchDoctors("Ahmed", pageable);
        }

        @Test
        @DisplayName("Rechercher des médecins - Aucun résultat")
        void searchDoctors_WithNoMatch_ShouldReturnEmptyPage() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

            when(doctorRepository.searchDoctors("NonExistent", pageable)).thenReturn(emptyPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.searchDoctors("NonExistent", pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEmpty();

            verify(doctorRepository, times(1)).searchDoctors("NonExistent", pageable);
        }

        @Test
        @DisplayName("Rechercher par spécialisation - Cardiologie")
        void searchDoctors_BySpecialization_ShouldReturnMatching() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            List<Doctor> doctors = Arrays.asList(testDoctor);
            Page<Doctor> doctorPage = new PageImpl<>(doctors, pageable, 1);

            when(doctorRepository.searchDoctors("Cardiologie", pageable)).thenReturn(doctorPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.searchDoctors("Cardiologie", pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getSpecialization()).isEqualTo("Cardiologie");

            verify(doctorRepository, times(1)).searchDoctors("Cardiologie", pageable);
        }
    }

    // ==================== UPDATE TESTS ====================

    @Nested
    @DisplayName("Tests de Mise à Jour de Médecin")
    class UpdateDoctorTests {

        @Test
        @DisplayName("Mettre à jour un médecin - Succès")
        void updateDoctor_WithValidData_ShouldReturnUpdatedDoctor() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.existsByProfessionalEmailAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByPhoneNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByRegistrationNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            testDoctorDTO.setFirstName("Mohamed");
            testDoctorDTO.setSpecialization("Neurologie");

            // When
            DoctorResponseDTO result = doctorService.updateDoctor(1L, testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).findById(1L);
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Mettre à jour un médecin - Non trouvé")
        void updateDoctor_WhenNotExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> doctorService.updateDoctor(999L, testDoctorDTO))
                    .isInstanceOf(DoctorNotFoundException.class)
                    .hasMessageContaining("999");

            verify(doctorRepository, times(1)).findById(999L);
            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Mettre à jour - Email déjà utilisé par un autre médecin")
        void updateDoctor_WhenEmailUsedByAnother_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.existsByProfessionalEmailAndIdNot(anyString(), eq(1L))).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> doctorService.updateDoctor(1L, testDoctorDTO))
                    .isInstanceOf(DoctorAlreadyExistsException.class)
                    .hasMessageContaining("email");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Mettre à jour - Téléphone déjà utilisé par un autre")
        void updateDoctor_WhenPhoneUsedByAnother_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.existsByProfessionalEmailAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByPhoneNumberAndIdNot(anyString(), eq(1L))).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> doctorService.updateDoctor(1L, testDoctorDTO))
                    .isInstanceOf(DoctorAlreadyExistsException.class)
                    .hasMessageContaining("phone number");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Mettre à jour - Numéro enregistrement utilisé par un autre")
        void updateDoctor_WhenRegistrationNumberUsedByAnother_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.existsByProfessionalEmailAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByPhoneNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByRegistrationNumberAndIdNot(anyString(), eq(1L))).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> doctorService.updateDoctor(1L, testDoctorDTO))
                    .isInstanceOf(DoctorAlreadyExistsException.class)
                    .hasMessageContaining("registration number");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Mettre à jour - Date de naissance invalide")
        void updateDoctor_WithInvalidDateOfBirth_ShouldThrowException() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().plusDays(1));
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));

            // When & Then
            assertThatThrownBy(() -> doctorService.updateDoctor(1L, testDoctorDTO))
                    .isInstanceOf(InvalidDoctorDataException.class)
                    .hasMessageContaining("future");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }
    }

    // ==================== DEACTIVATE / REACTIVATE TESTS ====================

    @Nested
    @DisplayName("Tests de Désactivation/Réactivation")
    class ActivationTests {

        @Test
        @DisplayName("Désactiver un médecin - Succès")
        void deactivateDoctor_WhenExists_ShouldSetIsActiveFalse() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            doctorService.deactivateDoctor(1L);

            // Then
            verify(doctorRepository, times(1)).findById(1L);
            verify(doctorRepository, times(1)).save(argThat(doctor ->
                    !doctor.getIsActive()
            ));
        }

        @Test
        @DisplayName("Désactiver un médecin - Non trouvé")
        void deactivateDoctor_WhenNotExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> doctorService.deactivateDoctor(999L))
                    .isInstanceOf(DoctorNotFoundException.class)
                    .hasMessageContaining("999");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Réactiver un médecin - Succès")
        void reactivateDoctor_WhenExists_ShouldSetIsActiveTrue() {
            // Given
            testDoctor.setIsActive(false);
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            doctorService.reactivateDoctor(1L);

            // Then
            verify(doctorRepository, times(1)).findById(1L);
            verify(doctorRepository, times(1)).save(argThat(doctor ->
                    doctor.getIsActive()
            ));
        }

        @Test
        @DisplayName("Réactiver un médecin - Non trouvé")
        void reactivateDoctor_WhenNotExists_ShouldThrowException() {
            // Given
            when(doctorRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> doctorService.reactivateDoctor(999L))
                    .isInstanceOf(DoctorNotFoundException.class)
                    .hasMessageContaining("999");

            verify(doctorRepository, never()).save(any(Doctor.class));
        }
    }

    // ==================== GET BY SPECIALIZATION TESTS ====================

    @Nested
    @DisplayName("Tests de Récupération par Spécialisation")
    class GetBySpecializationTests {

        @Test
        @DisplayName("Récupérer par spécialisation - Résultats trouvés")
        void getDoctorsBySpecialization_WhenExists_ShouldReturnList() {
            // Given
            Doctor doctor2 = new Doctor();
            doctor2.setId(2L);
            doctor2.setSpecialization("Cardiologie");

            when(doctorRepository.findBySpecialization("Cardiologie"))
                    .thenReturn(Arrays.asList(testDoctor, doctor2));

            // When
            List<DoctorResponseDTO> result = doctorService.getDoctorsBySpecialization("Cardiologie");

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
            assertThat(result).allMatch(dto -> dto.getSpecialization().equals("Cardiologie"));

            verify(doctorRepository, times(1)).findBySpecialization("Cardiologie");
        }

        @Test
        @DisplayName("Récupérer par spécialisation - Aucun résultat")
        void getDoctorsBySpecialization_WhenNone_ShouldReturnEmptyList() {
            // Given
            when(doctorRepository.findBySpecialization("Oncologie"))
                    .thenReturn(Collections.emptyList());

            // When
            List<DoctorResponseDTO> result = doctorService.getDoctorsBySpecialization("Oncologie");

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();

            verify(doctorRepository, times(1)).findBySpecialization("Oncologie");
        }
    }

    // ==================== STATISTICS TESTS ====================

    @Nested
    @DisplayName("Tests de Statistiques")
    class StatisticsTests {

        @Test
        @DisplayName("Obtenir les statistiques - Données complètes")
        void getDoctorStatistics_ShouldReturnCompleteStatistics() {
            // Given
            when(doctorRepository.count()).thenReturn(15L);
            when(doctorRepository.countByIsActiveTrue()).thenReturn(12L);
            when(doctorRepository.findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                    .thenReturn(Arrays.asList(testDoctor));
            when(doctorRepository.findAll()).thenReturn(Arrays.asList(testDoctor));
            when(doctorRepository.countByGender(Gender.MALE)).thenReturn(8L);
            when(doctorRepository.countByGender(Gender.FEMALE)).thenReturn(7L);

            // When
            DoctorStatisticsDTO result = doctorService.getDoctorStatistics();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalDoctors()).isEqualTo(15L);
            assertThat(result.getActiveDoctors()).isEqualTo(12L);
            assertThat(result.getInactiveDoctors()).isEqualTo(3L);
            assertThat(result.getSpecializationDistribution()).isNotEmpty();
            assertThat(result.getGenderDistribution()).isNotEmpty();
            assertThat(result.getExperienceLevelDistribution()).isNotEmpty();

            verify(doctorRepository, times(1)).count();
            verify(doctorRepository, times(1)).countByIsActiveTrue();
            verify(doctorRepository, atLeastOnce()).findByCreatedAtBetween(any(), any());
        }

        @Test
        @DisplayName("Obtenir les statistiques - Base de données vide")
        void getDoctorStatistics_WhenNoDoctors_ShouldReturnZeroStatistics() {
            // Given
            when(doctorRepository.count()).thenReturn(0L);
            when(doctorRepository.countByIsActiveTrue()).thenReturn(0L);
            when(doctorRepository.findByCreatedAtBetween(any(), any()))
                    .thenReturn(Collections.emptyList());
            when(doctorRepository.findAll()).thenReturn(Collections.emptyList());
            when(doctorRepository.countByGender(any())).thenReturn(0L);

            // When
            DoctorStatisticsDTO result = doctorService.getDoctorStatistics();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalDoctors()).isZero();
            assertThat(result.getActiveDoctors()).isZero();
            assertThat(result.getInactiveDoctors()).isZero();

            verify(doctorRepository, times(1)).count();
        }
    }

    // ==================== EDGE CASES TESTS ====================

    @Nested
    @DisplayName("Tests de Cas Limites")
    class EdgeCaseTests {

        @Test
        @DisplayName("Créer médecin avec âge minimum valide (18 ans)")
        void createDoctor_WithMinimumAge_ShouldSucceed() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().minusYears(18));
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            DoctorResponseDTO result = doctorService.createDoctor(testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Créer médecin - Tous les genres supportés")
        void createDoctor_WithAllGenders_ShouldSucceed() {
            // Test pour chaque genre
            for (Gender gender : Gender.values()) {
                // Given
                reset(doctorRepository);
                testDoctorDTO.setGender(gender);
                testDoctorDTO.setProfessionalEmail("doctor." + gender + "@hospital.ma");
                testDoctorDTO.setPhoneNumber("+21260000000" + gender.ordinal());
                testDoctorDTO.setRegistrationNumber("MED-" + gender + "-001");

                when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
                when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
                when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
                when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

                // When
                DoctorResponseDTO result = doctorService.createDoctor(testDoctorDTO);

                // Then
                assertThat(result).isNotNull();
                verify(doctorRepository, times(1)).save(any(Doctor.class));
            }
        }

        @Test
        @DisplayName("Recherche avec terme vide")
        void searchDoctors_WithEmptyTerm_ShouldCallRepository() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
            when(doctorRepository.searchDoctors("", pageable)).thenReturn(emptyPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.searchDoctors("", pageable);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).searchDoctors("", pageable);
        }

        @Test
        @DisplayName("Désactiver un médecin déjà inactif")
        void deactivateDoctor_WhenAlreadyInactive_ShouldStillWork() {
            // Given
            testDoctor.setIsActive(false);
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            doctorService.deactivateDoctor(1L);

            // Then
            verify(doctorRepository, times(1)).save(argThat(doctor ->
                    !doctor.getIsActive()
            ));
        }

        @Test
        @DisplayName("Réactiver un médecin déjà actif")
        void reactivateDoctor_WhenAlreadyActive_ShouldStillWork() {
            // Given
            testDoctor.setIsActive(true);
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            doctorService.reactivateDoctor(1L);

            // Then
            verify(doctorRepository, times(1)).save(argThat(doctor ->
                    doctor.getIsActive()
            ));
        }

        @Test
        @DisplayName("Mettre à jour avec les mêmes données")
        void updateDoctor_WithSameData_ShouldSucceed() {
            // Given
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.existsByProfessionalEmailAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByPhoneNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByRegistrationNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            DoctorResponseDTO result = doctorService.updateDoctor(1L, testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }
    }

    // ==================== VALIDATION TESTS ====================

    @Nested
    @DisplayName("Tests de Validation des Données")
    class ValidationTests {

        @Test
        @DisplayName("Validation - Date de naissance exactement aujourd'hui")
        void validateDoctor_WithTodayDateOfBirth_ShouldThrowException() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now());

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(InvalidDoctorDataException.class);
        }

        @Test
        @DisplayName("Validation - Date de naissance hier (valide)")
        void validateDoctor_WithYesterdayDateOfBirth_ShouldSucceed() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().minusDays(1));
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            DoctorResponseDTO result = doctorService.createDoctor(testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Validation - Âge de 99 ans (valide)")
        void validateDoctor_With99YearsAge_ShouldSucceed() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().minusYears(99).minusDays(1));
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When
            DoctorResponseDTO result = doctorService.createDoctor(testDoctorDTO);

            // Then
            assertThat(result).isNotNull();
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Validation - Âge de 101 ans (invalide)")
        void validateDoctor_With101YearsAge_ShouldThrowException() {
            // Given
            testDoctorDTO.setDateOfBirth(LocalDate.now().minusYears(101).minusDays(1));

            // When & Then
            assertThatThrownBy(() -> doctorService.createDoctor(testDoctorDTO))
                    .isInstanceOf(InvalidDoctorDataException.class)
                    .hasMessageContaining("age cannot exceed 100 years");
        }
    }

    // ==================== CONVERSION TESTS ====================

    @Nested
    @DisplayName("Tests de Conversion DTO <-> Entity")
    class ConversionTests {

        @Test
        @DisplayName("Conversion Entity vers ResponseDTO - Toutes les propriétés")
        void convertToResponseDTO_ShouldMapAllFields() {
            // Given
            testDoctor.setId(123L);
            testDoctor.setFirstName("Test");
            testDoctor.setLastName("Doctor");
            testDoctor.setGender(Gender.FEMALE);
            testDoctor.setDateOfBirth(LocalDate.of(1985, 3, 20));
            testDoctor.setPhoneNumber("+212611111111");
            testDoctor.setProfessionalEmail("test@hospital.ma");
            testDoctor.setRegistrationNumber("REG-123");
            testDoctor.setSpecialization("Pédiatrie");
            testDoctor.setIsActive(false);
            LocalDateTime now = LocalDateTime.now();
            testDoctor.setCreatedAt(now);
            testDoctor.setUpdatedAt(now);

            // When
            when(doctorRepository.findById(123L)).thenReturn(Optional.of(testDoctor));
            DoctorResponseDTO result = doctorService.getDoctorById(123L);

            // Then
            assertThat(result.getId()).isEqualTo(123L);
            assertThat(result.getFirstName()).isEqualTo("Test");
            assertThat(result.getLastName()).isEqualTo("Doctor");
            assertThat(result.getGender()).isEqualTo(Gender.FEMALE);
            assertThat(result.getDateOfBirth()).isEqualTo(LocalDate.of(1985, 3, 20));
            assertThat(result.getPhoneNumber()).isEqualTo("+212611111111");
            assertThat(result.getProfessionalEmail()).isEqualTo("test@hospital.ma");
            assertThat(result.getRegistrationNumber()).isEqualTo("REG-123");
            assertThat(result.getSpecialization()).isEqualTo("Pédiatrie");
            assertThat(result.getIsActive()).isFalse();
            assertThat(result.getCreatedAt()).isEqualTo(now);
            assertThat(result.getUpdatedAt()).isEqualTo(now);
        }

        @Test
        @DisplayName("Conversion DTO vers Entity lors de la création")
        void convertToEntity_DuringCreate_ShouldMapAllFields() {
            // Given
            testDoctorDTO.setFirstName("New");
            testDoctorDTO.setLastName("Doctor");
            testDoctorDTO.setGender(Gender.MALE);
            testDoctorDTO.setDateOfBirth(LocalDate.of(1990, 1, 1));
            testDoctorDTO.setPhoneNumber("+212622222222");
            testDoctorDTO.setProfessionalEmail("new@hospital.ma");
            testDoctorDTO.setRegistrationNumber("NEW-001");
            testDoctorDTO.setSpecialization("Chirurgie");

            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocation -> {
                Doctor saved = invocation.getArgument(0);
                assertThat(saved.getFirstName()).isEqualTo("New");
                assertThat(saved.getLastName()).isEqualTo("Doctor");
                assertThat(saved.getGender()).isEqualTo(Gender.MALE);
                assertThat(saved.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1));
                assertThat(saved.getPhoneNumber()).isEqualTo("+212622222222");
                assertThat(saved.getProfessionalEmail()).isEqualTo("new@hospital.ma");
                assertThat(saved.getRegistrationNumber()).isEqualTo("NEW-001");
                assertThat(saved.getSpecialization()).isEqualTo("Chirurgie");
                return testDoctor;
            });

            // When
            doctorService.createDoctor(testDoctorDTO);

            // Then
            verify(doctorRepository, times(1)).save(any(Doctor.class));
        }
    }

    // ==================== PERFORMANCE TESTS ====================

    @Nested
    @DisplayName("Tests de Performance")
    class PerformanceTests {

        @Test
        @DisplayName("Récupération de grande liste de médecins")
        void getAllDoctors_WithLargeDataset_ShouldHandleEfficiently() {
            // Given
            Pageable pageable = PageRequest.of(0, 100);
            List<Doctor> largeDoctorList = Collections.nCopies(100, testDoctor);
            Page<Doctor> doctorPage = new PageImpl<>(largeDoctorList, pageable, 100);

            when(doctorRepository.findByIsActiveTrue(pageable)).thenReturn(doctorPage);

            // When
            Page<DoctorResponseDTO> result = doctorService.getAllDoctors(pageable);

            // Then
            assertThat(result.getContent()).hasSize(100);
            verify(doctorRepository, times(1)).findByIsActiveTrue(pageable);
        }

        @Test
        @DisplayName("Statistiques avec beaucoup de spécialisations")
        void getStatistics_WithManySpecializations_ShouldCalculateCorrectly() {
            // Given
            Doctor cardio1 = createDoctorWithSpecialization(1L, "Cardiologie");
            Doctor cardio2 = createDoctorWithSpecialization(2L, "Cardiologie");
            Doctor neuro = createDoctorWithSpecialization(3L, "Neurologie");
            Doctor pediatre = createDoctorWithSpecialization(4L, "Pédiatrie");

            when(doctorRepository.count()).thenReturn(4L);
            when(doctorRepository.countByIsActiveTrue()).thenReturn(4L);
            when(doctorRepository.findByCreatedAtBetween(any(), any()))
                    .thenReturn(Collections.emptyList());
            when(doctorRepository.findAll())
                    .thenReturn(Arrays.asList(cardio1, cardio2, neuro, pediatre));
            when(doctorRepository.countByGender(any())).thenReturn(2L);

            // When
            DoctorStatisticsDTO result = doctorService.getDoctorStatistics();

            // Then
            assertThat(result.getSpecializationDistribution()).isNotEmpty();
            assertThat(result.getSpecializationDistribution().get("Cardiologie")).isEqualTo(2L);
            assertThat(result.getSpecializationDistribution().get("Neurologie")).isEqualTo(1L);
            assertThat(result.getSpecializationDistribution().get("Pédiatrie")).isEqualTo(1L);
        }

        private Doctor createDoctorWithSpecialization(Long id, String specialization) {
            Doctor doctor = new Doctor();
            doctor.setId(id);
            doctor.setSpecialization(specialization);
            doctor.setIsActive(true);
            doctor.setCreatedAt(LocalDateTime.now());
            return doctor;
        }
    }

    // ==================== INTEGRATION-LIKE TESTS ====================

    @Nested
    @DisplayName("Tests de Scénarios Complets")
    class CompleteScenarioTests {

        @Test
        @DisplayName("Scénario complet : Créer, récupérer, modifier, désactiver")
        void completeLifecycle_CreateGetUpdateDeactivate_ShouldWork() {
            // Given - Création
            when(doctorRepository.findByProfessionalEmail(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
            when(doctorRepository.save(any(Doctor.class))).thenReturn(testDoctor);

            // When - Créer
            DoctorResponseDTO created = doctorService.createDoctor(testDoctorDTO);
            assertThat(created).isNotNull();

            // Given - Récupération
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(testDoctor));

            // When - Récupérer
            DoctorResponseDTO retrieved = doctorService.getDoctorById(1L);
            assertThat(retrieved.getId()).isEqualTo(created.getId());

            // Given - Modification
            when(doctorRepository.existsByProfessionalEmailAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByPhoneNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);
            when(doctorRepository.existsByRegistrationNumberAndIdNot(anyString(), eq(1L))).thenReturn(false);

            testDoctorDTO.setFirstName("Updated");

            // When - Modifier
            DoctorResponseDTO updated = doctorService.updateDoctor(1L, testDoctorDTO);
            assertThat(updated).isNotNull();

            // When - Désactiver
            doctorService.deactivateDoctor(1L);

            // Then - Vérifier toutes les interactions
            verify(doctorRepository, times(3)).save(any(Doctor.class)); // create + update + deactivate
            verify(doctorRepository, times(2)).findById(1L); // get + update + deactivate
        }

        @Test
        @DisplayName("Scénario : Recherche et filtrage par spécialisation")
        void searchAndFilterBySpecialization_ShouldReturnCorrectResults() {
            // Given
            when(doctorRepository.findBySpecialization("Cardiologie"))
                    .thenReturn(Arrays.asList(testDoctor));

            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> searchPage = new PageImpl<>(Arrays.asList(testDoctor), pageable, 1);
            when(doctorRepository.searchDoctors("Cardiologie", pageable)).thenReturn(searchPage);

            // When
            List<DoctorResponseDTO> bySpecialization =
                    doctorService.getDoctorsBySpecialization("Cardiologie");
            Page<DoctorResponseDTO> bySearch =
                    doctorService.searchDoctors("Cardiologie", pageable);

            // Then
            assertThat(bySpecialization).hasSize(1);
            assertThat(bySearch.getContent()).hasSize(1);
            verify(doctorRepository, times(1)).findBySpecialization("Cardiologie");
            verify(doctorRepository, times(1)).searchDoctors("Cardiologie", pageable);
        }
    }
}