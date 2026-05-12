package com.example.paypalbraintree.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CardDataRequest(
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "Numero do cartao e obrigatorio")
        @Pattern(regexp = "^[0-9]{12,19}$", message = "Numero do cartao deve conter entre 12 e 19 digitos")
        String number,

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "CVV e obrigatorio")
        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV deve ter 3 ou 4 digitos")
        String cvv,

        @NotBlank(message = "Data de expiracao e obrigatoria")
        @Pattern(
                regexp = "^(0[1-9]|1[0-2])/(\\d{2}|\\d{4})$",
                message = "Data de expiracao deve estar no formato MM/YY ou MM/YYYY")
        String expirationDate,

        @NotBlank(message = "Nome no cartao e obrigatorio")
        @Size(max = 175, message = "Nome no cartao deve ter no maximo 175 caracteres")
        String cardholderName
) {
}
