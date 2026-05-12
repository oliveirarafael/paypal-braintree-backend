package com.example.paypalbraintree.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SaleRequest(
        @NotNull(message = "amount e obrigatorio")
        @DecimalMin(value = "0.01", message = "amount deve ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "amount deve ter no maximo 2 casas decimais")
        BigDecimal amount,

        @Valid
        @NotNull(message = "creditCard e obrigatorio")
        CardDataRequest creditCard,

        @Valid
        BillingAddressRequest billingAddress,

        @Size(max = 255, message = "orderId deve ter no maximo 255 caracteres")
        String orderId,

        @Size(max = 255, message = "merchantAccountId deve ter no maximo 255 caracteres")
        String merchantAccountId,

        Boolean submitForSettlement
) {
}
