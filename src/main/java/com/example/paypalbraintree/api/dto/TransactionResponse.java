package com.example.paypalbraintree.api.dto;

import java.util.List;

public record TransactionResponse(
        boolean success,
        String transactionId,
        String status,
        String type,
        String processorResponseCode,
        String processorResponseText,
        List<String> errors
) {
}
