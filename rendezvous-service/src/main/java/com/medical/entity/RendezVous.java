package com.medical.entity;

import jakarta.persistence.*;
import lombok.*;
import com.medical.enums.StatusRendezVous;
import com.medical.enums.TypeRendezVous;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "rendez_vous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rendez_vous")
    private Long idRendezVous;

    @Column(name = "date_rendez_vous")
    private String dateRendezVous;

    @Column(name = "heure_rdv")
    private String heureRdv;

    @Column(name = "id_patient")
    private Long idPatient;

    @Column(name = "id_medecin")
    private Long idMedecin;

    // ✅ FIX APPLIED HERE: Add the missing motif field
    @Column(name = "motif")
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusRendezVous status;

    @Column(name = "notes")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_rendez_vous")
    private TypeRendezVous typeRendezVous;
}