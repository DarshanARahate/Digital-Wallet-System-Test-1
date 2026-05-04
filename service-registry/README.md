Service Registry (Eureka Server)
A Spring Cloud Netflix Eureka Server used as a Service Registry for the Digital Wallet Microservices System.
It enables dynamic service discovery so that microservices can register themselves and communicate without hardcoded URLs.

Role in Architecture

API Gateway → Service Registry (Eureka) → Microservices

Purpose:
* Central registry for all microservices
* Enables service discovery
* Eliminates hardcoded service URLs
* Supports scalability and dynamic routing

Features
* Service registration and discovery
* Health monitoring of services
* Load balancing support (with Ribbon/LoadBalancer)
* Centralized microservice tracking

Tech Stack
* Spring Boot
* Spring Cloud Netflix Eureka Server
* Maven

Setup Instructions
1. Clone Repository

git clone https://github.com/your-username/service-registry.git


2. Enable Eureka Server
   Add annotation in main class:

@EnableEurekaServer
@SpringBootApplication
public class ServiceRegistryApplication {
  public static void main(String[] args) {
     SpringApplication.run(ServiceRegistryApplication.class, args);
  }
}

3. Configure application.yml

server:
port: 8761

eureka:
client:
register-with-eureka: false
fetch-registry: false

Eureka Dashboard
After running, access:

http://localhost:8761

You can view:
* Registered services
* Service health status
* Instance details