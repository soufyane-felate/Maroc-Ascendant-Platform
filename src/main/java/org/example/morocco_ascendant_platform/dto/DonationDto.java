package org.example.morocco_ascendant_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonationDto {
    private Long id;
    private String donorName;
    private String donorEmail;
    private Double amount;
    private String currency;
    private LocalDateTime createdAt;
    private String paymentStatus;
}
