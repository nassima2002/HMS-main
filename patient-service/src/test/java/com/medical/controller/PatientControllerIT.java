package com.medical.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.dto.PatientDTO;
import com.medical.enums.BloodType;
import com.medical.enums.Gender;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'Intégration pour PatientController
 *
 * Tests End-to-End de l'API REST:
 * - CRUD complet
 * - Recherche et filtrage
 * - Validation des données
 * - Gestion des erreurs
 * - Statistiques
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("PatientController - Tests d'Intégration")
class PatientControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private PatientDTO testPatientDTO;

    @BeforeEach
    void setUp() {
        testPatientDTO = new PatientDTO();
        testPatientDTO.setFirstName("Fatima");
        testPatientDTO.setLastName("Zahra");
        testPatientDTO.setEmail("fatima" + System.currentTimeMillis() + "@email.com");
        testPatientDTO.setPhoneNumber("+21260000" + System.currentTimeMillis() % 10000);
        testPatientDTO.setCin("AB" + System.currentTimeMillis() % 1000000);
        testPatientDTO.setDateOfBirth(LocalDate.of(1990, 5, 15));
        testPatientDTO.setGender(Gender.FEMALE);
        testPatientDTO.setAddress("123 Rue Mohammed V, Casablanca");
        testPatientDTO.setEmergencyContact("+212611111111");
        testPatientDTO.setBloodType(BloodType.A_POSITIVE);
        testPatientDTO.setAllergies("Aucune");
        testPatientDTO.setMedicalHistory("Aucun antécédent");
    }

    // ==================== CREATE TESTS ====================

    @Nested
    @DisplayName("📝 POST /api/patients - Création")
    class CreatePatientTests {

        @Test
        @DisplayName("✅ Créer un patient - Code 201")
        void createPatient_WithValidData_ShouldReturn201() throws Exception {
            mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.firstName").value("Fatima"))
                    .andExpect(jsonPath("$.lastName").value("Zahra"))
                    .andExpect(jsonPath("$.email").value(testPatientDTO.getEmail()))
                    .andExpect(jsonPath("$.cin").value(testPatientDTO.getCin()))
                    .andExpect(jsonPath("$.bloodType").value("A_POSITIVE"))
                    .andExpect(jsonPath("$.isActive").value(true));
        }

        @Test
        @DisplayName("❌ Créer avec données invalides - Code 400")
        void createPatient_WithInvalidData_ShouldReturn400() throws Exception {
            PatientDTO invalidDTO = new PatientDTO();
            // DTO vide (manque champs requis)

            mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("❌ Email dupliqué - Code 409")
        void createPatient_WithDuplicateEmail_ShouldReturn409() throws Exception {
            // Créer le premier patient
            mockMvc.perform(post("/api/patients")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testPatientDTO)));

            // Tenter de créer avec le même email
            mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isConflict());
        }
    }

    // ==================== READ TESTS ====================

    @Nested
    @DisplayName("📖 GET /api/patients - Récupération")
    class ReadPatientTests {

        @Test
        @DisplayName("✅ Récupérer tous les patients - Code 200")
        void getAllPatients_ShouldReturn200() throws Exception {
            // Créer un patient d'abord
            mockMvc.perform(post("/api/patients")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testPatientDTO)));

            // Récupérer tous
            mockMvc.perform(get("/api/patients"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                    .andExpect(jsonPath("$.totalElements").exists());
        }

        @Test
        @DisplayName("✅ Récupérer par ID - Code 200")
        void getPatientById_WhenExists_ShouldReturn200() throws Exception {
            // Créer un patient
            String response = mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andReturn().getResponse().getContentAsString();

            Long patientId = objectMapper.readTree(response).get("id").asLong();

            // Récupérer par ID
            mockMvc.perform(get("/api/patients/" + patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(patientId))
                    .andExpect(jsonPath("$.firstName").value("Fatima"));
        }

        @Test
        @DisplayName("❌ Récupérer par ID inexistant - Code 404")
        void getPatientById_WhenNotExists_ShouldReturn404() throws Exception {
            mockMvc.perform(get("/api/patients/99999"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("✅ Récupérer par CIN - Code 200")
        void getPatientByCin_WhenExists_ShouldReturn200() throws Exception {
            // Créer un patient
            mockMvc.perform(post("/api/patients")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testPatientDTO)));

            // Récupérer par CIN
            mockMvc.perform(get("/api/patients/cin/" + testPatientDTO.getCin()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cin").value(testPatientDTO.getCin()));
        }
    }

    // ==================== UPDATE TESTS ====================

    @Nested
    @DisplayName("✏️ PUT /api/patients/{id} - Mise à Jour")
    class UpdatePatientTests {

        @Test
        @DisplayName("✅ Mettre à jour un patient - Code 200")
        void updatePatient_WithValidData_ShouldReturn200() throws Exception {
            // Créer un patient
            String response = mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andReturn().getResponse().getContentAsString();

            Long patientId = objectMapper.readTree(response).get("id").asLong();

            // Mettre à jour
            testPatientDTO.setFirstName("Khadija");
            testPatientDTO.setAddress("456 Boulevard Hassan II, Rabat");

            mockMvc.perform(put("/api/patients/" + patientId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.firstName").value("Khadija"))
                    .andExpect(jsonPath("$.address").value("456 Boulevard Hassan II, Rabat"));
        }

        @Test
        @DisplayName("❌ Mettre à jour patient inexistant - Code 404")
        void updatePatient_WhenNotExists_ShouldReturn404() throws Exception {
            mockMvc.perform(put("/api/patients/99999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== DELETE TESTS ====================

    @Nested
    @DisplayName("🗑️ DELETE /api/patients/{id} - Désactivation")
    class DeletePatientTests {

        @Test
        @DisplayName("✅ Désactiver un patient - Code 204")
        void deactivatePatient_ShouldReturn204() throws Exception {
            // Créer un patient
            String response = mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andReturn().getResponse().getContentAsString();

            Long patientId = objectMapper.readTree(response).get("id").asLong();

            // Désactiver
            mockMvc.perform(delete("/api/patients/" + patientId))
                    .andExpect(status().isNoContent());

            // Vérifier désactivation
            mockMvc.perform(get("/api/patients/" + patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isActive").value(false));
        }

        @Test
        @DisplayName("✅ Réactiver un patient - Code 200")
        void reactivatePatient_ShouldReturn200() throws Exception {
            // Créer et désactiver
            String response = mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andReturn().getResponse().getContentAsString();

            Long patientId = objectMapper.readTree(response).get("id").asLong();

            mockMvc.perform(delete("/api/patients/" + patientId));

            // Réactiver
            mockMvc.perform(patch("/api/patients/" + patientId + "/reactivate"))
                    .andExpect(status().isOk());

            // Vérifier réactivation
            mockMvc.perform(get("/api/patients/" + patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isActive").value(true));
        }
    }

    // ==================== SEARCH TESTS ====================

    @Nested
    @DisplayName("🔍 GET /api/patients/search - Recherche")
    class SearchPatientTests {

        @Test
        @DisplayName("✅ Rechercher des patients - Code 200")
        void searchPatients_ShouldReturn200() throws Exception {
            // Créer un patient
            mockMvc.perform(post("/api/patients")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testPatientDTO)));

            // Rechercher
            mockMvc.perform(get("/api/patients/search")
                            .param("q", "Fatima"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @DisplayName("✅ Filtrer par groupe sanguin - Code 200")
        void getPatientsByBloodType_ShouldReturn200() throws Exception {
            // Créer un patient
            mockMvc.perform(post("/api/patients")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testPatientDTO)));

            // Filtrer par groupe sanguin
            mockMvc.perform(get("/api/patients/blood-type/A_POSITIVE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }
    }

    // ==================== STATISTICS TESTS ====================

    @Nested
    @DisplayName("📊 GET /api/patients/statistics - Statistiques")
    class StatisticsTests {

        @Test
        @DisplayName("✅ Obtenir les statistiques - Code 200")
        void getPatientStatistics_ShouldReturn200() throws Exception {
            mockMvc.perform(get("/api/patients/statistics"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalPatients").exists())
                    .andExpect(jsonPath("$.activePatients").exists())
                    .andExpect(jsonPath("$.inactivePatients").exists())
                    .andExpect(jsonPath("$.bloodTypeDistribution").exists());
        }
    }

    // ==================== VALIDATION TESTS ====================

    @Nested
    @DisplayName("✔️ Validation des Données")
    class ValidationTests {

        @Test
        @DisplayName("❌ Email invalide - Code 400")
        void createPatient_WithInvalidEmail_ShouldReturn400() throws Exception {
            testPatientDTO.setEmail("email-invalide");

            mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("❌ Date de naissance future - Code 400")
        void createPatient_WithFutureDateOfBirth_ShouldReturn400() throws Exception {
            testPatientDTO.setDateOfBirth(LocalDate.now().plusDays(1));

            mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("❌ CIN invalide - Code 400")
        void createPatient_WithInvalidCin_ShouldReturn400() throws Exception {
            testPatientDTO.setCin("123456"); // Format invalide

            mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ==================== SCENARIO TESTS ====================

    @Nested
    @DisplayName("🎬 Scénarios Complets")
    class ScenarioTests {

        @Test
        @DisplayName("📋 Scénario complet: Créer -> Récupérer -> Modifier -> Désactiver")
        void completePatientLifecycle_ShouldWork() throws Exception {
            // 1. Créer
            String createResponse = mockMvc.perform(post("/api/patients")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();

            Long patientId = objectMapper.readTree(createResponse).get("id").asLong();

            // 2. Récupérer
            mockMvc.perform(get("/api/patients/" + patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.firstName").value("Fatima"));

            // 3. Modifier
            testPatientDTO.setFirstName("Khadija");
            mockMvc.perform(put("/api/patients/" + patientId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testPatientDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.firstName").value("Khadija"));

            // 4. Désactiver
            mockMvc.perform(delete("/api/patients/" + patientId))
                    .andExpect(status().isNoContent());

            // 5. Vérifier désactivation
            mockMvc.perform(get("/api/patients/" + patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isActive").value(false));
        }

        @Test
        @DisplayName("📋 Scénario: Recherche multi-critères")
        void multiCriteriaSearch_ShouldWork() throws Exception {
            // Créer plusieurs patients
            for (int i = 0; i < 3; i++) {
                PatientDTO dto = new PatientDTO();
                dto.setFirstName("Patient" + i);
                dto.setLastName("Test" + i);
                dto.setEmail("patient" + i + System.currentTimeMillis() + "@test.com");
                dto.setPhoneNumber("+21260000" + i);
                dto.setCin("AB" + i);
                dto.setDateOfBirth(LocalDate.of(1990, 1, 1));
                dto.setGender(Gender.MALE);
                dto.setBloodType(BloodType.O_POSITIVE);

                mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)));
            }

            // Recherche par nom
            mockMvc.perform(get("/api/patients/search")
                            .param("q", "Patient"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));

            // Filtrage par groupe sanguin
            mockMvc.perform(get("/api/patients/blood-type/O_POSITIVE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
        }
    }
}