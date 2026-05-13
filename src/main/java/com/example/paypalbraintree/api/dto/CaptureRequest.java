package com.example.paypalbraintree.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record CaptureRequest(
        @DecimalMin(value = "0.01", message = "amount deve ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "amount deve ter no maximo 2 casas decimais")
        BigDecimal amount
) {
}
