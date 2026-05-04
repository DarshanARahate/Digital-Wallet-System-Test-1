Wallet Service
A Spring Boot-based microservice that manages user wallets and balance operations in the Digital Wallet System.

Role in Architecture
Client → API Gateway → Wallet Service → Transaction Service

Purpose:
* Create and manage user wallets
* Handle balance operations (Credit / Debit)
* Process money transfers
* Communicate with Transaction Service for logging

Features
* Create wallet for user
* Get wallet details
* Credit wallet balance
* Debit wallet balance
* Transfer money between wallets
* Publish transaction records

Tech Stack
* Spring Boot
* Spring Data JPA
* Feign Client
* MySQL
* Maven

API Endpoints:
Create Wallet
POST /api/wallets

Get Wallet
GET /api/wallets/{walletId}

Credit Wallet
POST /api/wallets/{walletId}/credit

Debit Wallet
POST /api/wallets/{walletId}/debit

Transfer Money
POST /api/wallets/transfer