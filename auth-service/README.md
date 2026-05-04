Auth Service
A Spring Boot-based Authentication Service for the Digital Wallet Microservices System. It handles user registration, login, and JWT token generation.

Role in Architecture

Client → API Gateway → Auth Service → JWT Token

Purpose:
* User authentication
* Secure login system
* JWT token generation for secured APIs
* Identity management for microservices

Features
* User registration
* User login
* Password encryption using BCrypt
* JWT token generation
* Duplicate user validation

Tech Stack
* Spring Boot
* Spring Security
* JWT (io.jsonwebtoken)
* Spring Data JPA
* MySQL
* Maven

API Endpoints
Register User

POST /api/auth/register

Login User

POST /api/auth/login


Request Examples:
Register Request

{
"username": "darshan",
"email": "test@test.com",
"password": "123456"
}

Login Request

{
"username": "darshan",
"password": "123456"
}

Authentication Flow:
1. User registers using /register
2. User logs in using /login
3. System validates credentials
4. JWT token is generated
5. Token is used for accessing secured APIs

Security:
* Passwords stored using BCrypt hashing
* JWT-based stateless authentication
* Prevents unauthorized access
* Secure token-based communication with Gateway

Setup Instructions:
1. Clone Repository
   git clone https://github.com/your-username/auth-service.git


2. Configure Database

spring:
datasource:
url: jdbc:mysql://localhost:3306/auth_db
username: root
password: your_password