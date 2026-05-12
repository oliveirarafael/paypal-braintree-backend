package com.example.paypalbraintree.api;

import com.example.paypalbraintree.api.dto.SaleRequest;
import com.example.paypalbraintree.api.dto.SaleResponse;
import com.example.paypalbraintree.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/sale")
    public ResponseEntity<SaleResponse> sale(@Valid @RequestBody SaleRequest request) {
        SaleResponse response = transactionService.sale(request);
        HttpStatus status = response.success() ? HttpStatus.CREATED : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(status).body(response);
    }
}
