package com.medical.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.entity.RendezVous;
import com.medical.enums.StatusRendezVous;
import com.medical.enums.TypeRendezVous;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'Intégration pour RendezVousController
 *
 * Tests End-to-End de l'API REST:
 * - CRUD complet de rendez-vous
 * - Gestion des statuts
 * - Recherche par patient/médecin
 * - Validation des données
 * - Gestion des erreurs
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("RendezVousController - Tests d'Intégration")
class RendezVousControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private RendezVous testRendezVous;

    @BeforeEach
    void setUp() {
        testRendezVous = new RendezVous();
        testRendezVous.setIdPatient(1L);
        testRendezVous.setIdMedecin(2L);
        testRendezVous.setDateRendezVous("2025-12-01");
        testRendezVous.setHeureRdv("10:00");
        testRendezVous.setMotif("Consultation générale");
        testRendezVous.setStatus(StatusRendezVous.PLANIFIE);
        testRendezVous.setTypeRendezVous(TypeRendezVous.CONSULTATION);
        testRendezVous.setNotes("Notes du rendez-vous");
    }

    // ==================== CREATE TESTS ====================

    @Nested
    @DisplayName("📝 POST /api/rendezvous - Création")
    class CreateRendezVousTests {

        @Test
        @DisplayName("✅ Créer un rendez-vous - Code 201")
        void createRendezVous_WithValidData_ShouldReturn201() throws Exception {
            mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.idRendezVous").exists())
                    .andExpect(jsonPath("$.idPatient").value(1))
                    .andExpect(jsonPath("$.idMedecin").value(2))
                    .andExpect(jsonPath("$.dateRendezVous").value("2025-12-01"))
                    .andExpect(jsonPath("$.heureRdv").value("10:00"))
                    .andExpect(jsonPath("$.status").value("PLANIFIE"))
                    .andExpect(jsonPath("$.typeRendezVous").value("CONSULTATION"));
        }

        @Test
        @DisplayName("❌ Créer sans Patient ID - Code 500")
        void createRendezVous_WithoutPatientId_ShouldReturn500() throws Exception {
            testRendezVous.setIdPatient(null);

            mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("❌ Créer sans Médecin ID - Code 500")
        void createRendezVous_WithoutMedecinId_ShouldReturn500() throws Exception {
            testRendezVous.setIdMedecin(null);

            mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("✅ Créer avec tous les types de rendez-vous")
        void createRendezVous_AllTypes_ShouldSucceed() throws Exception {
            for (TypeRendezVous type : TypeRendezVous.values()) {
                testRendezVous.setTypeRendezVous(type);
                testRendezVous.setIdPatient(1L + type.ordinal());
                testRendezVous.setIdMedecin(2L + type.ordinal());

                mockMvc.perform(post("/api/rendezvous")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testRendezVous)))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.typeRendezVous").value(type.name()));
            }
        }
    }

    // ==================== READ TESTS ====================

    @Nested
    @DisplayName("📖 GET /api/rendezvous - Récupération")
    class ReadRendezVousTests {

        @Test
        @DisplayName("✅ Récupérer tous les rendez-vous - Code 200")
        void getAllRendezVous_ShouldReturn200() throws Exception {
            // Créer un rendez-vous d'abord
            mockMvc.perform(post("/api/rendezvous")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testRendezVous)));

            // Récupérer tous
            mockMvc.perform(get("/api/rendezvous"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("✅ Récupérer par ID - Code 200")
        void getRendezVousById_WhenExists_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Récupérer par ID
            mockMvc.perform(get("/api/rendezvous/" + rdvId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.idRendezVous").value(rdvId))
                    .andExpect(jsonPath("$.idPatient").value(1))
                    .andExpect(jsonPath("$.motif").value("Consultation générale"));
        }

        @Test
        @DisplayName("❌ Récupérer par ID inexistant - Code 404")
        void getRendezVousById_WhenNotExists_ShouldReturn404() throws Exception {
            mockMvc.perform(get("/api/rendezvous/99999"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("✅ Récupérer par patient - Code 200")
        void getRendezVousByPatient_ShouldReturn200() throws Exception {
            // Créer plusieurs rendez-vous pour le même patient
            mockMvc.perform(post("/api/rendezvous")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testRendezVous)));

            testRendezVous.setDateRendezVous("2025-12-10");
            mockMvc.perform(post("/api/rendezvous")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testRendezVous)));

            // Récupérer par patient
            mockMvc.perform(get("/api/rendezvous/patient/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
        }

        @Test
        @DisplayName("✅ Récupérer par patient et médecin - Code 200")
        void getRendezVousByPatientAndMedecin_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            mockMvc.perform(post("/api/rendezvous")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testRendezVous)));

            // Récupérer par patient et médecin
            mockMvc.perform(get("/api/rendezvous/patient/1/medecin/2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("📭 Récupérer par patient inexistant - Liste vide")
        void getRendezVousByPatient_WhenNone_ShouldReturnEmptyList() throws Exception {
            mockMvc.perform(get("/api/rendezvous/patient/99999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    // ==================== UPDATE TESTS ====================

    @Nested
    @DisplayName("✏️ PUT /api/rendezvous/{id} - Mise à Jour")
    class UpdateRendezVousTests {

        @Test
        @DisplayName("✅ Mettre à jour un rendez-vous - Code 200")
        void updateRendezVous_WithValidData_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Mettre à jour
            testRendezVous.setDateRendezVous("2025-12-05");
            testRendezVous.setHeureRdv("15:00");
            testRendezVous.setMotif("Consultation de suivi");
            testRendezVous.setStatus(StatusRendezVous.CONFIRME);

            mockMvc.perform(put("/api/rendezvous/" + rdvId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dateRendezVous").value("2025-12-05"))
                    .andExpect(jsonPath("$.heureRdv").value("15:00"))
                    .andExpect(jsonPath("$.motif").value("Consultation de suivi"));
        }

        @Test
        @DisplayName("❌ Mettre à jour rendez-vous inexistant - Code 404")
        void updateRendezVous_WhenNotExists_ShouldReturn404() throws Exception {
            mockMvc.perform(put("/api/rendezvous/99999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== STATUS UPDATE TESTS ====================

    @Nested
    @DisplayName("🔄 PUT /api/rendezvous/{id}/status - Gestion Statuts")
    class UpdateStatusTests {

        @Test
        @DisplayName("✅ Mettre à jour le statut - PLANIFIE → CONFIRME")
        void updateStatus_ToConfirme_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Mettre à jour le statut
            Map<String, String> statusUpdate = new HashMap<>();
            statusUpdate.put("status", "CONFIRME");

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(statusUpdate)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CONFIRME"));
        }

        @Test
        @DisplayName("✅ Mettre à jour le statut - CONFIRME → TERMINE")
        void updateStatus_ToTermine_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Mettre à jour le statut
            Map<String, String> statusUpdate = new HashMap<>();
            statusUpdate.put("status", "TERMINE");

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(statusUpdate)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("TERMINE"));
        }

        @Test
        @DisplayName("✅ Annuler un rendez-vous - PLANIFIE → ANNULE")
        void updateStatus_ToAnnule_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Annuler le rendez-vous
            Map<String, String> statusUpdate = new HashMap<>();
            statusUpdate.put("status", "ANNULE");

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(statusUpdate)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ANNULE"));
        }

        @Test
        @DisplayName("❌ Mettre à jour avec statut invalide - Code 500")
        void updateStatus_WithInvalidStatus_ShouldReturn500() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Tenter avec statut invalide
            Map<String, String> statusUpdate = new HashMap<>();
            statusUpdate.put("status", "STATUT_INVALIDE");

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(statusUpdate)))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("❌ Mettre à jour statut sans body - Code 400")
        void updateStatus_WithoutBody_ShouldReturn400() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Tenter sans body
            Map<String, String> emptyBody = new HashMap<>();

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(emptyBody)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("✅ Tous les statuts valides - Vérification complète")
        void updateStatus_AllValidStatuses_ShouldSucceed() throws Exception {
            for (StatusRendezVous status : StatusRendezVous.values()) {
                // Créer un nouveau rendez-vous pour chaque test
                String response = mockMvc.perform(post("/api/rendezvous")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testRendezVous)))
                        .andReturn().getResponse().getContentAsString();

                Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

                // Mettre à jour avec le statut
                Map<String, String> statusUpdate = new HashMap<>();
                statusUpdate.put("status", status.name());

                mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(statusUpdate)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").value(status.name()));
            }
        }
    }

    // ==================== DELETE TESTS ====================

    @Nested
    @DisplayName("🗑️ DELETE /api/rendezvous/{id} - Suppression")
    class DeleteRendezVousTests {

        @Test
        @DisplayName("✅ Supprimer un rendez-vous - Code 200")
        void deleteRendezVous_WhenExists_ShouldReturn200() throws Exception {
            // Créer un rendez-vous
            String response = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(response).get("idRendezVous").asLong();

            // Supprimer
            mockMvc.perform(delete("/api/rendezvous/" + rdvId))
                    .andExpect(status().isOk());

            // Vérifier suppression
            mockMvc.perform(get("/api/rendezvous/" + rdvId))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("❌ Supprimer rendez-vous inexistant - Code 404")
        void deleteRendezVous_WhenNotExists_ShouldReturn404() throws Exception {
            mockMvc.perform(delete("/api/rendezvous/99999"))
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== SCENARIO TESTS ====================

    @Nested
    @DisplayName("🎬 Scénarios Complets")
    class ScenarioTests {

        @Test
        @DisplayName("📋 Scénario complet: Créer → Récupérer → Modifier → Annuler")
        void completeRendezVousLifecycle_ShouldWork() throws Exception {
            // 1. Créer
            String createResponse = mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();

            Long rdvId = objectMapper.readTree(createResponse).get("idRendezVous").asLong();

            // 2. Récupérer
            mockMvc.perform(get("/api/rendezvous/" + rdvId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("PLANIFIE"));

            // 3. Confirmer
            Map<String, String> confirmStatus = new HashMap<>();
            confirmStatus.put("status", "CONFIRME");

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(confirmStatus)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CONFIRME"));

            // 4. Modifier
            testRendezVous.setDateRendezVous("2025-12-10");
            mockMvc.perform(put("/api/rendezvous/" + rdvId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dateRendezVous").value("2025-12-10"));

            // 5. Annuler
            Map<String, String> cancelStatus = new HashMap<>();
            cancelStatus.put("status", "ANNULE");

            mockMvc.perform(put("/api/rendezvous/" + rdvId + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(cancelStatus)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ANNULE"));
        }

        @Test
        @DisplayName("📋 Scénario: Multiple rendez-vous pour un patient")
        void multipleAppointmentsForPatient_ShouldWork() throws Exception {
            // Créer plusieurs rendez-vous
            for (int i = 0; i < 3; i++) {
                testRendezVous.setDateRendezVous("2025-12-0" + (i + 1));
                testRendezVous.setHeureRdv((10 + i) + ":00");
                testRendezVous.setIdMedecin((long) (2 + i));

                mockMvc.perform(post("/api/rendezvous")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(testRendezVous)))
                        .andExpect(status().isCreated());
            }

            // Récupérer tous les rendez-vous du patient
            mockMvc.perform(get("/api/rendezvous/patient/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
        }

        @Test
        @DisplayName("📋 Scénario: Workflow complet patient-médecin")
        void patientDoctorWorkflow_ShouldWork() throws Exception {
            Long patientId = 10L;
            Long medecinId = 20L;

            // 1. Créer un rendez-vous
            testRendezVous.setIdPatient(patientId);
            testRendezVous.setIdMedecin(medecinId);

            mockMvc.perform(post("/api/rendezvous")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(testRendezVous)))
                    .andExpect(status().isCreated());

            // 2. Vérifier que le patient a un rendez-vous
            mockMvc.perform(get("/api/rendezvous/patient/" + patientId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

            // 3. Vérifier la combinaison patient-médecin
            mockMvc.perform(get("/api/rendezvous/patient/" + patientId + "/medecin/" + medecinId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                    .andExpect(jsonPath("$[0].idPatient").value(patientId))
                    .andExpect(jsonPath("$[0].idMedecin").value(medecinId));
        }
    }
}