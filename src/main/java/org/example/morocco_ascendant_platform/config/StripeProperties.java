package org.example.morocco_ascendant_platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "stripe")
@Data
public class StripeProperties {
    private String secretKey;
    private String publishableKey;
}
