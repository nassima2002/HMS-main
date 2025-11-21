
package com.billing.dto;

import com.billing.enums.BillingStatus;
import com.billing.enums.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingResponseDTO {
    private Long id;
    private Long patientId;
    private Long medecinId;
    private Long rendezVousId;
    private Double amount;
    private String description;
    private BillingStatus status;
    private PaymentMode paymentMode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}