package org.example.morocco_ascendant_platform;

import org.example.morocco_ascendant_platform.config.StripeProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(StripeProperties.class)
public class MoroccoAscendantPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(MoroccoAscendantPlatformApplication.class, args);
    }

}
