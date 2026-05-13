package com.example.paypalbraintree.api;

import com.example.paypalbraintree.api.dto.AuthorizeRequest;
import com.example.paypalbraintree.api.dto.CaptureRequest;
import com.example.paypalbraintree.api.dto.TransactionResponse;
import com.example.paypalbraintree.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/authorize")
    public ResponseEntity<TransactionResponse> authorize(@Valid @RequestBody AuthorizeRequest request) {
        TransactionResponse response = transactionService.authorize(request);
        HttpStatus status = response.success() ? HttpStatus.CREATED : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(status).body(response);
    }

    @PostMapping("/{transactionId}/capture")
    public ResponseEntity<TransactionResponse> capture(
            @PathVariable @NotBlank(message = "transactionId e obrigatorio") String transactionId,
            @Valid @RequestBody(required = false) CaptureRequest request) {
        TransactionResponse response = transactionService.capture(transactionId, request);
        HttpStatus status = response.success() ? HttpStatus.OK : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(status).body(response);
    }

    @PostMapping("/{transactionId}/void")
    public ResponseEntity<TransactionResponse> voidAuthorization(
            @PathVariable @NotBlank(message = "transactionId e obrigatorio") String transactionId) {
        TransactionResponse response = transactionService.voidAuthorization(transactionId);
        HttpStatus status = response.success() ? HttpStatus.OK : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(status).body(response);
    }
}
