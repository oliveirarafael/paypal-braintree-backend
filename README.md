# Integracao PayPal/Braintree (Sandbox) - Back-end Java

Projeto de exemplo para processar transacao `sale` via API de back-end usando o SDK Java da Braintree (PayPal), sem front-end.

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

## 3. Fazer transacao sem front-end

Endpoint:

- `POST /api/transactions/sale`

Moeda:

- A moeda da transacao e definida pelo `merchantAccountId` na Braintree.
- Se voce nao enviar `merchantAccountId`, o gateway usa a conta padrao (normalmente USD).
- Para cobrar em Real (BRL), envie no payload um `merchantAccountId` configurado em BRL no seu sandbox.

Exemplo de chamada:

```powershell
curl -X POST "http://localhost:8080/api/transactions/sale" `
  -H "Content-Type: application/json" `
  -d '{
    "amount": 10.00,
    "orderId": "pedido-123",
    "merchantAccountId": "SEU_MERCHANT_ACCOUNT_BRL",
    "submitForSettlement": true,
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

## 4. Respostas

Sucesso (`201 Created`):

```json
{
  "success": true,
  "transactionId": "abc123",
  "status": "submitted_for_settlement",
  "type": "credit",
  "processorResponseCode": "1000",
  "processorResponseText": "Approved",
  "errors": []
}
```

Falha de validacao de entrada (`400 Bad Request`) ou de negocio do gateway (`422 Unprocessable Entity`).

## Campos aceitos no payload

- `amount` (obrigatorio, > 0)
- `creditCard.number` (obrigatorio, 12 a 19 digitos)
- `creditCard.cvv` (obrigatorio, 3 ou 4 digitos)
- `creditCard.expirationDate` (obrigatorio, `MM/YY` ou `MM/YYYY`)
- `creditCard.cardholderName` (obrigatorio)
- `billingAddress` (opcional)
- `orderId` (opcional)
- `merchantAccountId` (opcional)
- `submitForSettlement` (opcional, default `true`)
