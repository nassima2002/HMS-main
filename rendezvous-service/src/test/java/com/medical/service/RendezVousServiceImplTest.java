package com.medical.service;

import com.medical.entity.RendezVous;
import com.medical.enums.StatusRendezVous;
import com.medical.enums.TypeRendezVous;
import com.medical.repository.RendezVousRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests Unitaires pour RendezVousServiceImpl
 *
 * Structure:
 * - CREATE: Création de rendez-vous
 * - READ: Récupération de rendez-vous
 * - UPDATE: Mise à jour de rendez-vous
 * - DELETE: Suppression de rendez-vous
 * - STATUS: Gestion des statuts
 * - SEARCH: Recherche par patient/médecin
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RendezVousService - Tests Unitaires")
class RendezVousServiceImplTest {

    @Mock
    private RendezVousRepository repository;

    @InjectMocks
    private RendezVousServiceImpl service;

    private RendezVous testRendezVous;

    @BeforeEach
    void setUp() {
        testRendezVous = new RendezVous();
        testRendezVous.setIdRendezVous(1L);
        testRendezVous.setIdPatient(1L);
        testRendezVous.setIdMedecin(2L);
        testRendezVous.setDateRendezVous("2025-12-01");
        testRendezVous.setHeureRdv("10:00");
        testRendezVous.setMotif("Consultation générale");
        testRendezVous.setStatus(StatusRendezVous.PLANIFIE);
        testRendezVous.setTypeRendezVous(TypeRendezVous.CONSULTATION);
        testRendezVous.setNotes("Notes du patient");
    }

    @AfterEach
    void tearDown() {
        reset(repository);
    }

    // ==================== GET ALL TESTS ====================

    @Nested
    @DisplayName("📋 GET ALL - Récupération de Tous les Rendez-vous")
    class GetAllTests {

        @Test
        @DisplayName("✅ Récupérer tous - Liste avec résultats")
        void getAll_WhenRendezVousExist_ShouldReturnList() {
            // Given
            RendezVous rdv2 = new RendezVous();
            rdv2.setIdRendezVous(2L);
            rdv2.setIdPatient(2L);
            rdv2.setIdMedecin(3L);

            when(repository.findAll()).thenReturn(Arrays.asList(testRendezVous, rdv2));

            // When
            List<RendezVous> result = service.getAll();

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getIdRendezVous()).isEqualTo(1L);
            assertThat(result.get(1).getIdRendezVous()).isEqualTo(2L);

            verify(repository, times(1)).findAll();
        }

        @Test
        @DisplayName("📭 Récupérer tous - Liste vide")
        void getAll_WhenNoRendezVous_ShouldReturnEmptyList() {
            // Given
            when(repository.findAll()).thenReturn(Collections.emptyList());

            // When
            List<RendezVous> result = service.getAll();

            // Then
            assertThat(result).isEmpty();

            verify(repository, times(1)).findAll();
        }
    }

    // ==================== GET BY ID TESTS ====================

    @Nested
    @DisplayName("🔍 GET BY ID - Récupération par ID")
    class GetByIdTests {

        @Test
        @DisplayName("✅ Récupérer par ID - Rendez-vous existe")
        void getById_WhenExists_ShouldReturnOptional() {
            // Given
            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));

            // When
            Optional<RendezVous> result = service.getById(1L);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getIdRendezVous()).isEqualTo(1L);
            assertThat(result.get().getMotif()).isEqualTo("Consultation générale");

            verify(repository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("📭 Récupérer par ID - N'existe pas")
        void getById_WhenNotExists_ShouldReturnEmpty() {
            // Given
            when(repository.findById(999L)).thenReturn(Optional.empty());

            // When
            Optional<RendezVous> result = service.getById(999L);

            // Then
            assertThat(result).isEmpty();

            verify(repository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("🔢 Récupérer par ID null")
        void getById_WhenIdIsNull_ShouldReturnEmpty() {
            // Given
            when(repository.findById(null)).thenReturn(Optional.empty());

            // When
            Optional<RendezVous> result = service.getById(null);

            // Then
            assertThat(result).isEmpty();
        }
    }

    // ==================== SAVE TESTS ====================

    @Nested
    @DisplayName("💾 SAVE - Sauvegarde de Rendez-vous")
    class SaveTests {

        @Test
        @DisplayName("✅ Sauvegarder un rendez-vous - Succès")
        void save_WithValidData_ShouldReturnSaved() {
            // Given
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            RendezVous result = service.save(testRendezVous);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getIdRendezVous()).isEqualTo(1L);
            assertThat(result.getIdPatient()).isEqualTo(1L);
            assertThat(result.getIdMedecin()).isEqualTo(2L);

            verify(repository, times(1)).save(testRendezVous);
        }

        @Test
        @DisplayName("❌ Sauvegarder - Patient ID null")
        void save_WhenPatientIdIsNull_ShouldThrowException() {
            // Given
            testRendezVous.setIdPatient(null);

            // When & Then
            assertThatThrownBy(() -> service.save(testRendezVous))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Patient ID");

            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Sauvegarder - Médecin ID null")
        void save_WhenMedecinIdIsNull_ShouldThrowException() {
            // Given
            testRendezVous.setIdMedecin(null);

            // When & Then
            assertThatThrownBy(() -> service.save(testRendezVous))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Médecin ID");

            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Sauvegarder - Patient ET Médecin ID null")
        void save_WhenBothIdsAreNull_ShouldThrowException() {
            // Given
            testRendezVous.setIdPatient(null);
            testRendezVous.setIdMedecin(null);

            // When & Then
            assertThatThrownBy(() -> service.save(testRendezVous))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Patient ID");

            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("✅ Sauvegarder - Tous les types de rendez-vous")
        void save_AllRendezVousTypes_ShouldSucceed() {
            // Test tous les types de rendez-vous
            for (TypeRendezVous type : TypeRendezVous.values()) {
                reset(repository);
                testRendezVous.setTypeRendezVous(type);
                when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

                // When
                RendezVous result = service.save(testRendezVous);

                // Then
                assertThat(result).isNotNull();
                assertThat(result.getTypeRendezVous()).isEqualTo(type);
                verify(repository, times(1)).save(any(RendezVous.class));
            }
        }
    }

    // ==================== UPDATE TESTS ====================

    @Nested
    @DisplayName("✏️ UPDATE - Mise à Jour de Rendez-vous")
    class UpdateTests {

        @Test
        @DisplayName("✅ Mettre à jour un rendez-vous - Succès")
        void update_WhenExists_ShouldReturnUpdated() {
            // Given
            RendezVous updatedData = new RendezVous();
            updatedData.setDateRendezVous("2025-12-02");
            updatedData.setHeureRdv("14:00");
            updatedData.setIdPatient(1L);
            updatedData.setIdMedecin(2L);
            updatedData.setMotif("Consultation de suivi");
            updatedData.setStatus(StatusRendezVous.CONFIRME);
            updatedData.setTypeRendezVous(TypeRendezVous.CONSULTATION);
            updatedData.setNotes("Notes mises à jour");

            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            RendezVous result = service.update(1L, updatedData);

            // Then
            assertThat(result).isNotNull();
            verify(repository, times(1)).findById(1L);
            verify(repository, times(1)).save(any(RendezVous.class));
        }

        @Test
        @DisplayName("❌ Mettre à jour - Rendez-vous non trouvé")
        void update_WhenNotExists_ShouldThrowException() {
            // Given
            when(repository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> service.update(999L, testRendezVous))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("non trouvé");

            verify(repository, times(1)).findById(999L);
            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("✅ Mettre à jour - Changement de statut")
        void update_ChangingStatus_ShouldSucceed() {
            // Given
            RendezVous updatedData = new RendezVous();
            updatedData.setIdPatient(1L);
            updatedData.setIdMedecin(2L);
            updatedData.setDateRendezVous("2025-12-01");
            updatedData.setHeureRdv("10:00");
            updatedData.setStatus(StatusRendezVous.CONFIRME);
            updatedData.setTypeRendezVous(TypeRendezVous.CONSULTATION);

            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            service.update(1L, updatedData);

            // Then
            verify(repository, times(1)).save(argThat(rdv ->
                    rdv.getStatus() == StatusRendezVous.CONFIRME
            ));
        }
    }

    // ==================== DELETE TESTS ====================

    @Nested
    @DisplayName("🗑️ DELETE - Suppression de Rendez-vous")
    class DeleteTests {

        @Test
        @DisplayName("✅ Supprimer un rendez-vous - Succès")
        void delete_WhenExists_ShouldDelete() {
            // Given
            when(repository.existsById(1L)).thenReturn(true);
            doNothing().when(repository).deleteById(1L);

            // When
            service.delete(1L);

            // Then
            verify(repository, times(1)).existsById(1L);
            verify(repository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("❌ Supprimer - Rendez-vous non trouvé")
        void delete_WhenNotExists_ShouldThrowException() {
            // Given
            when(repository.existsById(999L)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> service.delete(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("non trouvé");

            verify(repository, times(1)).existsById(999L);
            verify(repository, never()).deleteById(any());
        }

        @Test
        @DisplayName("❌ Supprimer - Exception lors de la suppression")
        void delete_WhenDeletionFails_ShouldThrowException() {
            // Given
            when(repository.existsById(1L)).thenReturn(true);
            doThrow(new RuntimeException("Contrainte référentielle"))
                    .when(repository).deleteById(1L);

            // When & Then
            assertThatThrownBy(() -> service.delete(1L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Impossible de supprimer");

            verify(repository, times(1)).deleteById(1L);
        }
    }

    // ==================== UPDATE STATUS TESTS ====================

    @Nested
    @DisplayName("🔄 UPDATE STATUS - Mise à Jour du Statut")
    class UpdateStatusTests {

        @Test
        @DisplayName("✅ Mettre à jour le statut - PLANIFIE → CONFIRME")
        void updateStatus_ToPlanifie_ShouldSucceed() {
            // Given
            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            RendezVous result = service.updateStatus(1L, "CONFIRME");

            // Then
            assertThat(result).isNotNull();
            verify(repository, times(1)).save(argThat(rdv ->
                    rdv.getStatus() == StatusRendezVous.CONFIRME
            ));
        }

        @Test
        @DisplayName("✅ Mettre à jour le statut - CONFIRME → TERMINE")
        void updateStatus_ToTermine_ShouldSucceed() {
            // Given
            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            RendezVous result = service.updateStatus(1L, "TERMINE");

            // Then
            assertThat(result).isNotNull();
            verify(repository, times(1)).save(argThat(rdv ->
                    rdv.getStatus() == StatusRendezVous.TERMINE
            ));
        }

        @Test
        @DisplayName("✅ Mettre à jour le statut - Annulation")
        void updateStatus_ToAnnule_ShouldSucceed() {
            // Given
            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            RendezVous result = service.updateStatus(1L, "ANNULE");

            // Then
            assertThat(result).isNotNull();
            verify(repository, times(1)).save(argThat(rdv ->
                    rdv.getStatus() == StatusRendezVous.ANNULE
            ));
        }

        @Test
        @DisplayName("❌ Mettre à jour - Statut invalide")
        void updateStatus_WithInvalidStatus_ShouldThrowException() {
            // Given
            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));

            // When & Then
            assertThatThrownBy(() -> service.updateStatus(1L, "STATUT_INVALIDE"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Statut invalide");

            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Mettre à jour statut - Rendez-vous non trouvé")
        void updateStatus_WhenNotExists_ShouldThrowException() {
            // Given
            when(repository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> service.updateStatus(999L, "CONFIRME"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("non trouvé");

            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("✅ Tous les statuts valides - Vérification complète")
        void updateStatus_AllValidStatuses_ShouldSucceed() {
            // Test tous les statuts valides
            for (StatusRendezVous status : StatusRendezVous.values()) {
                reset(repository);
                when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
                when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

                // When
                RendezVous result = service.updateStatus(1L, status.name());

                // Then
                assertThat(result).isNotNull();
                verify(repository, times(1)).save(any(RendezVous.class));
            }
        }

        @Test
        @DisplayName("✅ Statut en minuscules - Conversion automatique")
        void updateStatus_WithLowercaseStatus_ShouldConvertAndSucceed() {
            // Given
            when(repository.findById(1L)).thenReturn(Optional.of(testRendezVous));
            when(repository.save(any(RendezVous.class))).thenReturn(testRendezVous);

            // When
            RendezVous result = service.updateStatus(1L, "confirme");

            // Then
            assertThat(result).isNotNull();
            verify(repository, times(1)).save(any(RendezVous.class));
        }
    }

    // ==================== GET BY PATIENT TESTS ====================

    @Nested
    @DisplayName("👤 GET BY PATIENT - Récupération par Patient")
    class GetByPatientTests {

        @Test
        @DisplayName("✅ Récupérer par patient - Résultats trouvés")
        void getByPatient_WhenExists_ShouldReturnList() {
            // Given
            RendezVous rdv2 = new RendezVous();
            rdv2.setIdRendezVous(2L);
            rdv2.setIdPatient(1L);
            rdv2.setIdMedecin(3L);

            when(repository.findByIdPatient(1L))
                    .thenReturn(Arrays.asList(testRendezVous, rdv2));

            // When
            List<RendezVous> result = service.getByPatient(1L);

            // Then
            assertThat(result).hasSize(2);
            assertThat(result).allMatch(rdv -> rdv.getIdPatient().equals(1L));

            verify(repository, times(1)).findByIdPatient(1L);
        }

        @Test
        @DisplayName("📭 Récupérer par patient - Aucun résultat")
        void getByPatient_WhenNone_ShouldReturnEmptyList() {
            // Given
            when(repository.findByIdPatient(999L)).thenReturn(Collections.emptyList());

            // When
            List<RendezVous> result = service.getByPatient(999L);

            // Then
            assertThat(result).isEmpty();

            verify(repository, times(1)).findByIdPatient(999L);
        }
    }

    // ==================== GET BY PATIENT AND MEDECIN TESTS ====================

    @Nested
    @DisplayName("👤👨‍⚕️ GET BY PATIENT AND MEDECIN - Récupération Combinée")
    class GetByPatientAndMedecinTests {

        @Test
        @DisplayName("✅ Récupérer par patient et médecin - Résultats trouvés")
        void getByPatientAndMedecin_WhenExists_ShouldReturnList() {
            // Given
            when(repository.findByIdPatientAndIdMedecin(1L, 2L))
                    .thenReturn(Arrays.asList(testRendezVous));

            // When
            List<RendezVous> result = service.getByPatientAndMedecin(1L, 2L);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIdPatient()).isEqualTo(1L);
            assertThat(result.get(0).getIdMedecin()).isEqualTo(2L);

            verify(repository, times(1)).findByIdPatientAndIdMedecin(1L, 2L);
        }

        @Test
        @DisplayName("📭 Récupérer - Aucun résultat")
        void getByPatientAndMedecin_WhenNone_ShouldReturnEmptyList() {
            // Given
            when(repository.findByIdPatientAndIdMedecin(1L, 999L))
                    .thenReturn(Collections.emptyList());

            // When
            List<RendezVous> result = service.getByPatientAndMedecin(1L, 999L);

            // Then
            assertThat(result).isEmpty();

            verify(repository, times(1)).findByIdPatientAndIdMedecin(1L, 999L);
        }

        @Test
        @DisplayName("❌ Patient ID null - Retourne liste vide")
        void getByPatientAndMedecin_WhenPatientIdNull_ShouldReturnEmptyList() {
            // When
            List<RendezVous> result = service.getByPatientAndMedecin(null, 2L);

            // Then
            assertThat(result).isEmpty();

            verify(repository, never()).findByIdPatientAndIdMedecin(any(), any());
        }

        @Test
        @DisplayName("❌ Médecin ID null - Retourne liste vide")
        void getByPatientAndMedecin_WhenMedecinIdNull_ShouldReturnEmptyList() {
            // When
            List<RendezVous> result = service.getByPatientAndMedecin(1L, null);

            // Then
            assertThat(result).isEmpty();

            verify(repository, never()).findByIdPatientAndIdMedecin(any(), any());
        }

        @Test
        @DisplayName("❌ Les deux IDs null - Retourne liste vide")
        void getByPatientAndMedecin_WhenBothIdsNull_ShouldReturnEmptyList() {
            // When
            List<RendezVous> result = service.getByPatientAndMedecin(null, null);

            // Then
            assertThat(result).isEmpty();

            verify(repository, never()).findByIdPatientAndIdMedecin(any(), any());
        }

        @Test
        @DisplayName("📭 Repository retourne null - Retourne liste vide")
        void getByPatientAndMedecin_WhenRepositoryReturnsNull_ShouldReturnEmptyList() {
            // Given
            when(repository.findByIdPatientAndIdMedecin(1L, 2L)).thenReturn(null);

            // When
            List<RendezVous> result = service.getByPatientAndMedecin(1L, 2L);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("✅ Plusieurs rendez-vous - Même patient et médecin")
        void getByPatientAndMedecin_MultipleAppointments_ShouldReturnAll() {
            // Given
            RendezVous rdv2 = new RendezVous();
            rdv2.setIdRendezVous(2L);
            rdv2.setIdPatient(1L);
            rdv2.setIdMedecin(2L);
            rdv2.setDateRendezVous("2025-12-10");

            RendezVous rdv3 = new RendezVous();
            rdv3.setIdRendezVous(3L);
            rdv3.setIdPatient(1L);
            rdv3.setIdMedecin(2L);
            rdv3.setDateRendezVous("2025-12-15");

            when(repository.findByIdPatientAndIdMedecin(1L, 2L))
                    .thenReturn(Arrays.asList(testRendezVous, rdv2, rdv3));

            // When
            List<RendezVous> result = service.getByPatientAndMedecin(1L, 2L);

            // Then
            assertThat(result).hasSize(3);
            assertThat(result).allMatch(rdv ->
                    rdv.getIdPatient().equals(1L) && rdv.getIdMedecin().equals(2L)
            );
        }
    }
}