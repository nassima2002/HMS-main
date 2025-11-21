package com.billing.dto;

import com.billing.enums.BillingStatus;
import com.billing.enums.PaymentMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingRequestDTO {

    @NotNull(message = "Patient ID est obligatoire")
    private Long patientId;

    @NotNull(message = "Médecin ID est obligatoire")
    private Long medecinId;

    @NotNull(message = "Rendez-vous ID est obligatoire")
    private Long rendezVousId;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être positif")
    private Double amount;

    private String description;

    @NotNull(message = "Le statut est obligatoire")
    private BillingStatus status;

    @NotNull(message = "Le mode de paiement est obligatoire")
    private PaymentMode paymentMode;

}



