package com.example.paypalbraintree.config;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Environment;
import java.util.Locale;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BraintreeProperties.class)
public class BraintreeConfig {

    @Bean
    public BraintreeGateway braintreeGateway(BraintreeProperties properties) {
        Environment environment = switch (properties.getEnvironment().toLowerCase(Locale.ROOT)) {
            case "sandbox" -> Environment.SANDBOX;
            case "production" -> Environment.PRODUCTION;
            default -> throw new IllegalArgumentException(
                    "braintree.environment invalido. Use 'sandbox' ou 'production'.");
        };

        return new BraintreeGateway(
                environment,
                properties.getMerchantId(),
                properties.getPublicKey(),
                properties.getPrivateKey());
    }
}
