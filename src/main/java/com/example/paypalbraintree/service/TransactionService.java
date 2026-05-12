package com.example.paypalbraintree.service;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.TransactionRequest;
import com.braintreegateway.ValidationError;
import com.example.paypalbraintree.api.dto.BillingAddressRequest;
import com.example.paypalbraintree.api.dto.SaleRequest;
import com.example.paypalbraintree.api.dto.SaleResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TransactionService {

    private final BraintreeGateway gateway;

    public TransactionService(BraintreeGateway gateway) {
        this.gateway = gateway;
    }

    public SaleResponse sale(SaleRequest saleRequest) {
        TransactionRequest request = new TransactionRequest()
                .amount(saleRequest.amount());

        if (StringUtils.hasText(saleRequest.orderId())) {
            request.orderId(saleRequest.orderId());
        }

        if (StringUtils.hasText(saleRequest.merchantAccountId())) {
            request.merchantAccountId(saleRequest.merchantAccountId());
        }

        request.creditCard()
                .number(saleRequest.creditCard().number())
                .cvv(saleRequest.creditCard().cvv())
                .expirationDate(saleRequest.creditCard().expirationDate())
                .cardholderName(saleRequest.creditCard().cardholderName())
                .done();

        addBillingAddressIfPresent(request, saleRequest.billingAddress());

        boolean submitForSettlement =
                saleRequest.submitForSettlement() == null || saleRequest.submitForSettlement();

        request.options()
                .submitForSettlement(submitForSettlement)
                .done();

        Result<Transaction> result = gateway.transaction().sale(request);
        return toSaleResponse(result);
    }

    private static void addBillingAddressIfPresent(TransactionRequest request, BillingAddressRequest billingAddress) {
        if (billingAddress == null) {
            return;
        }

        var addressRequest = request.billingAddress();

        if (StringUtils.hasText(billingAddress.firstName())) {
            addressRequest.firstName(billingAddress.firstName());
        }
        if (StringUtils.hasText(billingAddress.lastName())) {
            addressRequest.lastName(billingAddress.lastName());
        }
        if (StringUtils.hasText(billingAddress.streetAddress())) {
            addressRequest.streetAddress(billingAddress.streetAddress());
        }
        if (StringUtils.hasText(billingAddress.extendedAddress())) {
            addressRequest.extendedAddress(billingAddress.extendedAddress());
        }
        if (StringUtils.hasText(billingAddress.locality())) {
            addressRequest.locality(billingAddress.locality());
        }
        if (StringUtils.hasText(billingAddress.region())) {
            addressRequest.region(billingAddress.region());
        }
        if (StringUtils.hasText(billingAddress.postalCode())) {
            addressRequest.postalCode(billingAddress.postalCode());
        }
        if (StringUtils.hasText(billingAddress.countryCodeAlpha2())) {
            addressRequest.countryCodeAlpha2(billingAddress.countryCodeAlpha2());
        }

        addressRequest.done();
    }

    private static SaleResponse toSaleResponse(Result<Transaction> result) {
        if (result.isSuccess()) {
            Transaction transaction = result.getTarget();
            return new SaleResponse(
                    true,
                    transaction.getId(),
                    safeString(transaction.getStatus()),
                    safeString(transaction.getType()),
                    transaction.getProcessorResponseCode(),
                    transaction.getProcessorResponseText(),
                    List.of());
        }

        Transaction transaction = result.getTransaction();
        List<String> errors = result.getErrors()
                .getAllDeepValidationErrors()
                .stream()
                .map(TransactionService::formatValidationError)
                .toList();

        if (errors.isEmpty()) {
            errors = List.of("A transacao nao foi aprovada.");
        }

        return new SaleResponse(
                false,
                transaction != null ? transaction.getId() : null,
                transaction != null ? safeString(transaction.getStatus()) : null,
                transaction != null ? safeString(transaction.getType()) : null,
                transaction != null ? transaction.getProcessorResponseCode() : null,
                transaction != null ? transaction.getProcessorResponseText() : null,
                errors);
    }

    private static String formatValidationError(ValidationError error) {
        return error.getAttribute() + " (" + error.getCode() + "): " + error.getMessage();
    }

    private static String safeString(Object value) {
        return value == null ? null : value.toString();
    }
}
