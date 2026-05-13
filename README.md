# Integracao PayPal/Braintree (Sandbox) - Back-end Java

Projeto de exemplo para processar cartao no fluxo de 2 etapas:

1. `authorize`: prende o limite no cartao
2. `capture`: captura depois para cobrar de fato

Tambem inclui `void` para cancelar autorizacao quando necessario.

## Stack

- Java 21
- Spring Boot 3.3.5
- Maven
- Braintree Java SDK 3.48.0

## Importante (PCI)

Este projeto envia dados brutos de cartao (`number`, `cvv`, `expirationDate`) direto no servidor usando `TransactionRequest.creditCard(...)`.
Esse modelo normalmente exige conformidade PCI SAQ D.

Referencia oficial:
- [Transaction: Sale (Java)](https://developer.paypal.com/braintree/docs/reference/request/transaction/sale/java/#credit_card)

## 1. Configurar credenciais sandbox

No PowerShell (sessao atual):

```powershell
$env:BRAINTREE_ENVIRONMENT="sandbox"
$env:BRAINTREE_MERCHANT_ID="seu_merchant_id"
$env:BRAINTREE_PUBLIC_KEY="sua_public_key"
$env:BRAINTREE_PRIVATE_KEY="sua_private_key"
```

Tambem existe o arquivo de exemplo:

- `.env.example`

## 2. Subir a aplicacao

```powershell
mvn spring-boot:run
```

Aplicacao inicia em `http://localhost:8080`.

## 3. Endpoints

- `POST /api/transactions/authorize`
- `POST /api/transactions/{transactionId}/capture`
- `POST /api/transactions/{transactionId}/void`

Moeda:

- A moeda da transacao e definida pelo `merchantAccountId` na Braintree.
- Se voce nao enviar `merchantAccountId`, o gateway usa a conta padrao (normalmente USD).
- Para cobrar em Real (BRL), envie no payload um `merchantAccountId` configurado em BRL no seu sandbox.

## 4. Exemplo de autorizacao

```powershell
curl -X POST "http://localhost:8080/api/transactions/authorize" `
  -H "Content-Type: application/json" `
  -d '{
    "amount": 10.00,
    "orderId": "pedido-123",
    "merchantAccountId": "SEU_MERCHANT_ACCOUNT_BRL",
    "creditCard": {
      "number": "4111111111111111",
      "cvv": "123",
      "expirationDate": "12/2030",
      "cardholderName": "Teste Sandbox"
    },
    "billingAddress": {
      "firstName": "Joao",
      "lastName": "Silva",
      "streetAddress": "Rua Exemplo, 100",
      "locality": "Sao Paulo",
      "region": "SP",
      "postalCode": "01000-000",
      "countryCodeAlpha2": "BR"
    }
  }'
```

Resposta esperada: `201 Created` com `status` igual a `authorized`.

## 5. Exemplo de captura

Captura total (sem body):

```powershell
curl -X POST "http://localhost:8080/api/transactions/SEU_TRANSACTION_ID/capture"
```

Captura parcial (com body):

```powershell
curl -X POST "http://localhost:8080/api/transactions/SEU_TRANSACTION_ID/capture" `
  -H "Content-Type: application/json" `
  -d '{
    "amount": 5.00
  }'
```

Resposta esperada: `200 OK` com `status` como `submitted_for_settlement` (ou estado posterior).

## 6. Exemplo de cancelamento da autorizacao (void)

```powershell
curl -X POST "http://localhost:8080/api/transactions/SEU_TRANSACTION_ID/void"
```

## 7. Respostas de erro

- `400 Bad Request`: erro de validacao de entrada
- `404 Not Found`: transacao nao encontrada
- `422 Unprocessable Entity`: erro de negocio do gateway

## Campos aceitos

Autorizacao (`/authorize`):
- `amount` (obrigatorio, > 0)
- `creditCard.number` (obrigatorio, 12 a 19 digitos)
- `creditCard.cvv` (obrigatorio, 3 ou 4 digitos)
- `creditCard.expirationDate` (obrigatorio, `MM/YY` ou `MM/YYYY`)
- `creditCard.cardholderName` (obrigatorio)
- `billingAddress` (opcional)
- `orderId` (opcional)
- `merchantAccountId` (opcional)

Captura (`/{transactionId}/capture`):
- `amount` (opcional, > 0, para captura parcial)
