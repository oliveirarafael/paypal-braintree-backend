package com.example.paypalbraintree.api.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BillingAddressRequest(
        @Size(max = 255, message = "firstName deve ter no maximo 255 caracteres")
        String firstName,

        @Size(max = 255, message = "lastName deve ter no maximo 255 caracteres")
        String lastName,

        @Size(max = 255, message = "streetAddress deve ter no maximo 255 caracteres")
        String streetAddress,

        @Size(max = 255, message = "extendedAddress deve ter no maximo 255 caracteres")
        String extendedAddress,

        @Size(max = 255, message = "locality deve ter no maximo 255 caracteres")
        String locality,

        @Size(max = 255, message = "region deve ter no maximo 255 caracteres")
        String region,

        @Pattern(
                regexp = "^[A-Za-z0-9 -]{4,9}$",
                message = "postalCode deve ter entre 4 e 9 caracteres alfanumericos")
        String postalCode,

        @Pattern(
                regexp = "^[A-Z]{2}$",
                message = "countryCodeAlpha2 deve usar 2 letras maiusculas (ex.: BR, US)")
        String countryCodeAlpha2
) {
}
