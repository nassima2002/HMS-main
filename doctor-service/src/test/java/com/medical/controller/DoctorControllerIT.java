package com.doctors.controller;

import com.doctors.dto.DoctorDTO;
import com.doctors.enums.Gender;
import com.fasterxml.jackson.databind.ObjectMapper;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Doctor Controller - Tests d'Intégration")
class DoctorControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private DoctorDTO testDoctorDTO;

    @BeforeEach
    void setUp() {
        testDoctorDTO = new DoctorDTO();
        testDoctorDTO.setFirstName("Ahmed");
        testDoctorDTO.setLastName("Benali");
        testDoctorDTO.setGender(Gender.MALE);
        testDoctorDTO.setDateOfBirth(LocalDate.of(1980, 5, 15));
        testDoctorDTO.setPhoneNumber("+212600000001");
        testDoctorDTO.setProfessionalEmail("dr.benali" + System.currentTimeMillis() + "@hospital.ma");
        testDoctorDTO.setRegistrationNumber("MED-" + System.currentTimeMillis());
        testDoctorDTO.setSpecialization("Cardiologie");
    }

    @Test
    @DisplayName("POST /api/doctors - Créer un médecin")
    void createDoctor_ShouldReturn201() throws Exception {
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Ahmed"))
                .andExpect(jsonPath("$.lastName").value("Benali"))
                .andExpect(jsonPath("$.specialization").value("Cardiologie"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @DisplayName("GET /api/doctors - Récupérer tous les médecins")
    void getAllDoctors_ShouldReturn200() throws Exception {
        // Créer d'abord un médecin
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testDoctorDTO)));

        // Récupérer tous
        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("GET /api/doctors/{id} - Récupérer par ID")
    void getDoctorById_WhenExists_ShouldReturn200() throws Exception {
        // Créer un médecin
        String response = mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andReturn().getResponse().getContentAsString();

        Long doctorId = objectMapper.readTree(response).get("id").asLong();

        // Récupérer par ID
        mockMvc.perform(get("/api/doctors/" + doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(doctorId))
                .andExpect(jsonPath("$.firstName").value("Ahmed"));
    }

    @Test
    @DisplayName("GET /api/doctors/{id} - Non trouvé")
    void getDoctorById_WhenNotExists_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/doctors/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/doctors/{id} - Mettre à jour")
    void updateDoctor_ShouldReturn200() throws Exception {
        // Créer un médecin
        String response = mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andReturn().getResponse().getContentAsString();

        Long doctorId = objectMapper.readTree(response).get("id").asLong();

        // Mettre à jour
        testDoctorDTO.setFirstName("Mohamed");
        testDoctorDTO.setSpecialization("Neurologie");

        mockMvc.perform(put("/api/doctors/" + doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mohamed"))
                .andExpect(jsonPath("$.specialization").value("Neurologie"));
    }

    @Test
    @DisplayName("DELETE /api/doctors/{id} - Désactiver")
    void deactivateDoctor_ShouldReturn204() throws Exception {
        // Créer un médecin
        String response = mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andReturn().getResponse().getContentAsString();

        Long doctorId = objectMapper.readTree(response).get("id").asLong();

        // Désactiver
        mockMvc.perform(delete("/api/doctors/" + doctorId))
                .andExpect(status().isNoContent());

        // Vérifier désactivation
        mockMvc.perform(get("/api/doctors/" + doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));
    }

    @Test
    @DisplayName("PATCH /api/doctors/{id}/reactivate - Réactiver")
    void reactivateDoctor_ShouldReturn200() throws Exception {
        // Créer et désactiver
        String response = mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andReturn().getResponse().getContentAsString();

        Long doctorId = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/doctors/" + doctorId));

        // Réactiver
        mockMvc.perform(patch("/api/doctors/" + doctorId + "/reactivate"))
                .andExpect(status().isOk());

        // Vérifier réactivation
        mockMvc.perform(get("/api/doctors/" + doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @DisplayName("GET /api/doctors/search?q=Ahmed - Rechercher")
    void searchDoctors_ShouldReturnMatching() throws Exception {
        // Créer un médecin
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testDoctorDTO)));

        // Rechercher
        mockMvc.perform(get("/api/doctors/search")
                        .param("q", "Ahmed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("GET /api/doctors/specialization/Cardiologie")
    void getDoctorsBySpecialization_ShouldReturnList() throws Exception {
        // Créer un médecin
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testDoctorDTO)));

        // Récupérer par spécialisation
        mockMvc.perform(get("/api/doctors/specialization/Cardiologie"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("GET /api/doctors/statistics - Statistiques")
    void getDoctorStatistics_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/doctors/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDoctors").exists())
                .andExpect(jsonPath("$.activeDoctors").exists());
    }

    @Test
    @DisplayName("POST /api/doctors - Validation échoue")
    void createDoctor_WhenInvalid_ShouldReturn400() throws Exception {
        DoctorDTO invalidDTO = new DoctorDTO();
        // DTO vide (manque champs requis)

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/doctors - Email dupliqué")
    void createDoctor_WhenDuplicateEmail_ShouldReturn409() throws Exception {
        // Créer le premier médecin
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testDoctorDTO)));

        // Tenter de créer avec le même email
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDoctorDTO)))
                .andExpect(status().isConflict());
    }
}