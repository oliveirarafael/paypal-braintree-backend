package com.example.paypalbraintree.service;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.TransactionRequest;
import com.braintreegateway.ValidationError;
import com.example.paypalbraintree.api.dto.AuthorizeRequest;
import com.example.paypalbraintree.api.dto.BillingAddressRequest;
import com.example.paypalbraintree.api.dto.CaptureRequest;
import com.example.paypalbraintree.api.dto.TransactionResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final BraintreeGateway gateway;

    public TransactionService(BraintreeGateway gateway) {
        this.gateway = gateway;
    }

    public TransactionResponse authorize(AuthorizeRequest authorizeRequest) {
        log.info(
                "processo=authorize etapa=inicio amount={} orderId={} merchantAccountId={}",
                authorizeRequest.amount(),
                safeLogValue(authorizeRequest.orderId()),
                safeLogValue(authorizeRequest.merchantAccountId()));

        TransactionRequest request = buildBaseTransactionRequest(authorizeRequest);

        request.options()
                .submitForSettlement(false)
                .done();

        Result<Transaction> result = gateway.transaction().sale(request);
        TransactionResponse response = toResponse(result, "A transacao nao foi autorizada.", null);
        logProcessOutcome("authorize", response);
        return response;
    }

    public TransactionResponse capture(String transactionId, CaptureRequest captureRequest) {
        log.info(
                "processo=capture etapa=inicio transactionId={} amount={}",
                transactionId,
                captureRequest != null ? captureRequest.amount() : null);

        Transaction currentTransaction = gateway.transaction().find(transactionId);
        log.info(
                "processo=capture etapa=validacao transactionId={} statusAtual={}",
                transactionId,
                safeString(currentTransaction.getStatus()));

        if (!isAuthorized(currentTransaction)) {
            TransactionResponse response = new TransactionResponse(
                    false,
                    currentTransaction.getId(),
                    safeString(currentTransaction.getStatus()),
                    safeString(currentTransaction.getType()),
                    currentTransaction.getProcessorResponseCode(),
                    currentTransaction.getProcessorResponseText(),
                    List.of("A transacao nao esta em status authorized e nao pode ser capturada."));
            logProcessOutcome("capture", response);
            return response;
        }

        Result<Transaction> result = captureRequest != null && captureRequest.amount() != null
                ? gateway.transaction().submitForSettlement(transactionId, captureRequest.amount())
                : gateway.transaction().submitForSettlement(transactionId);

        TransactionResponse response = toResponse(result, "A transacao nao foi capturada.", transactionId);
        logProcessOutcome("capture", response);
        return response;
    }

    public TransactionResponse voidAuthorization(String transactionId) {
        log.info("processo=void etapa=inicio transactionId={}", transactionId);
        Result<Transaction> result = gateway.transaction().voidTransaction(transactionId);
        TransactionResponse response = toResponse(result, "A transacao nao foi cancelada.", transactionId);
        logProcessOutcome("void", response);
        return response;
    }

    private static TransactionRequest buildBaseTransactionRequest(AuthorizeRequest authorizeRequest) {
        TransactionRequest request = new TransactionRequest()
                .amount(authorizeRequest.amount());

        if (StringUtils.hasText(authorizeRequest.orderId())) {
            request.orderId(authorizeRequest.orderId());
        }

        if (StringUtils.hasText(authorizeRequest.merchantAccountId())) {
            request.merchantAccountId(authorizeRequest.merchantAccountId());
        }

        request.creditCard()
                .number(authorizeRequest.creditCard().number())
                .cvv(authorizeRequest.creditCard().cvv())
                .expirationDate(authorizeRequest.creditCard().expirationDate())
                .cardholderName(authorizeRequest.creditCard().cardholderName())
                .done();

        addBillingAddressIfPresent(request, authorizeRequest.billingAddress());
        return request;
    }

    private static boolean isAuthorized(Transaction transaction) {
        return transaction != null
                && "authorized".equalsIgnoreCase(safeString(transaction.getStatus()));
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

    private static TransactionResponse toResponse(
            Result<Transaction> result,
            String fallbackError,
            String requestedTransactionId) {
        if (result.isSuccess()) {
            Transaction transaction = result.getTarget();
            return new TransactionResponse(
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
            errors = List.of(fallbackError);
        }

        return new TransactionResponse(
                false,
                transaction != null ? transaction.getId() : requestedTransactionId,
                transaction != null ? safeString(transaction.getStatus()) : null,
                transaction != null ? safeString(transaction.getType()) : null,
                transaction != null ? transaction.getProcessorResponseCode() : null,
                transaction != null ? transaction.getProcessorResponseText() : null,
                errors);
    }

    private static String formatValidationError(ValidationError error) {
        return error.getAttribute() + " (" + error.getCode() + "): " + error.getMessage();
    }

    private static String safeLogValue(String value) {
        return StringUtils.hasText(value) ? value : "-";
    }

    private static void logProcessOutcome(String process, TransactionResponse response) {
        if (response.success()) {
            log.info(
                    "processo={} resultado=sucesso transactionId={} status={} type={} processorResponseCode={} processorResponseText={}",
                    process,
                    response.transactionId(),
                    response.status(),
                    response.type(),
                    response.processorResponseCode(),
                    response.processorResponseText());
            return;
        }

        log.warn(
                "processo={} resultado=falha transactionId={} status={} type={} processorResponseCode={} processorResponseText={} errors={}",
                process,
                response.transactionId(),
                response.status(),
                response.type(),
                response.processorResponseCode(),
                response.processorResponseText(),
                response.errors());
    }

    private static String safeString(Object value) {
        return value == null ? null : value.toString();
    }
}
