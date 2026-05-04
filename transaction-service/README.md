Transaction Service
A Spring Boot-based microservice that handles transaction storage and retrieval for the Digital Wallet System.

Role in Architecture

Wallet Service → Transaction Service → Database

Purpose:
* Store all wallet transactions
* Track CREDIT / DEBIT / TRANSFER activities
* Maintain transaction history per wallet
* Provide audit trail for all operations

Features
* Save transaction records
* Fetch wallet transaction history
* Track transaction status (SUCCESS / FAILED)
* Support for CREDIT / DEBIT / TRANSFER types

Tech Stack
* Spring Boot
* Spring Data JPA
* MySQL
* Maven

API Endpoints:
Save Transaction

POST /api/transactions

Get Wallet History

GET /api/transactions/wallet/{walletId}


Request Example

{
"fromWalletId": "W1",
"toWalletId": "W2",
"type": "CREDIT",
"amount": 100.00,
"status": "SUCCESS"
}