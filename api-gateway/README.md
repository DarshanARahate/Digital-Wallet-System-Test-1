API Gateway Service

A Spring Cloud Gateway-based API Gateway for the Digital Wallet Microservices System.
It acts as a single entry point for all client requests and routes them to backend microservices (Auth, Wallet, Transaction).


Architecture Overview

The system follows a Microservices Architecture:

Client → API Gateway → Microservices
                         │
      ┌──────────────────┼──────────────────┐
      │                  │                  │
 Auth Service      Wallet Service   Transaction Service


Responsibilities of API Gateway

Centralized request routing

Authentication & Authorization (JWT validation)

Request filtering & security enforcement

Logging & tracing (optional)

Service abstraction from clients


Security Approach

The API Gateway implements JWT-based security.


Authentication Flow

User logs in via Auth Service

JWT token is generated

Client sends token in request header:Authorization: Bearer <token>

Gateway validates JWT token

If valid → request is forwarded to microservice

If invalid → request is rejected (401 Unauthorized)


Security Features

JWT Token Validation Filter

Stateless authentication

Route-level security

Unauthorized access protection

Centralized security layer


API Routing

The Gateway exposes unified endpoints and forwards them internally.


Auth Service Routes

/api/auth/**
→ http://AUTH-SERVICE/api/auth/**


Wallet Service Routes

/api/wallets/**
→ http://WALLET-SERVICE/api/wallets/**


Transaction Service Routes

/api/transactions/**
→ http://TRANSACTION-SERVICE/api/transactions/**


Tech Stack

Spring Boot

Spring Cloud Gateway

Spring Security

JWT (io.jsonwebtoken)

Eureka Client (optional)

Maven


Setup Instructions

1. Clone Repository

git clone https://github.com/your-username/api-gateway.git


2. Configure application.yml

server:
  port: 8080

spring:
  application:
    name: API-GATEWAY

  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/auth/**

        - id: wallet-service
          uri: http://localhost:8082
          predicates:
            - Path=/api/wallets/**

        - id: transaction-service
          uri: http://localhost:8083
          predicates:
            - Path=/api/transactions/**


3. Run API Gateway

mvn spring-boot:run


Authentication Usage

Step 1: Login

POST /api/auth/login


Step 2: Get Token

{
  "token": "eyJhbGciOiJIUzI1NiIs..."
}


Step 3: Use Token in Requests

Authorization: Bearer <JWT_TOKEN>


Example API Flow

1. Register User

POST /api/auth/register

2. Login User

POST /api/auth/login

3. Create Wallet

POST /api/wallets

4. Credit Wallet

POST /api/wallets/{walletId}/credit

5. View Transactions

GET /api/transactions/wallet/{walletId}


Assumptions

All microservices run locally on fixed ports:

Auth Service → 8081

Wallet Service → 8082

Transaction Service → 8083

JWT secret is shared between Auth Service and Gateway

No service discovery (Eureka optional)

Basic security implemented


Error Handling Strategy

Error Type

Response Code

Invalid JWT

401 Unauthorized

Missing Token

401 Unauthorized

Invalid Route

404 Not Found

Service Down

503 Service Unavailable

