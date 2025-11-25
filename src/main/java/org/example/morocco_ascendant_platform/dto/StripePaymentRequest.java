package org.example.morocco_ascendant_platform.dto;

import lombok.Data;

@Data
public class StripePaymentRequest {
    private Double amount;
    private String currency;
    private String token; // Stripe token generated on the client-side
    private String donorName;
    private String donorEmail;
}
