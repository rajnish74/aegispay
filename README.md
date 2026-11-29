# AegisPay — Payment Infrastructure Platform

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square)

**AegisPay** is a modular, production-oriented payment infrastructure platform inspired by Stripe and Razorpay. It is built around strict financial engineering principles: lowest-unit integer currency storage (`BIGINT` paise), database-enforced state machines, pessimistic locking against race conditions, PCI-DSS scoped card tokenization (AES-256-GCM), and an upcoming double-entry ledger and ML fraud engine.

---

## Architecture & Engineering Highlights

- **Modular Monolith (Package-by-Feature):** Clean domain boundaries (`auth`, `merchant`, `order`, `payment`, `vault`, `common`) ready for independent scaling.
- **Dual Authentication Layer:**
    - **Dashboard / Admin:** Stateless JWT (`Authorization: Bearer <token>`) with BCrypt password hashing and RBAC.
    - **Server-to-Server Merchant APIs:** High-entropy `sk_test_...` keys verified via `X-API-Key` header using SHA-256 hashing (show-once secret policy).
- **Core Payment Engine:**
    - **Idempotency:** Database-enforced `UNIQUE (merchant_id, idempotency_key)` constraint prevents duplicate charges on network retries.
    - **Concurrency Control:** Pessimistic row locking (`SELECT ... FOR UPDATE`) on orders prevents concurrent double-charging.
    - **Strategy Pattern & Java 21 Sealed Types:** Dedicated processors (`UPI`, `CARD`, `NETBANKING`, `WALLET`) backed by polymorphic `sealed interface PaymentDetails`.
- **PCI-DSS Scoped Card Vault:** Validates cards via Luhn algorithm, encrypts PAN with **AES-256-GCM** (random 12-byte IV), never persists CVV, and issues reusable `tok_card_...` tokens.
- **Schema Governance:** Versioned Flyway migrations (`V1`–`V6`) with Hibernate `ddl-auto: validate`.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Core Backend** | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, MapStruct, Flyway |
| **Database** | PostgreSQL 16 (Dockerized) |
| **API Docs** | OpenAPI 3 / Swagger UI (`springdoc-openapi`) |
| **Upcoming** | Redis (Rate Limiting & Caching), React + TypeScript, Python FastAPI (ML Fraud Scoring) |

---

## Project Roadmap

- [x] **Phase 1–2:** System architecture, monorepo setup, Dockerized PostgreSQL, Flyway baseline
- [x] **Phase 3:** Auth module (`register`, `login`, `me`), JWT filter, RBAC, Swagger UI, Global Exception Handler
- [x] **Phase 4:** Merchant onboarding, KYC status, `SecureRandom` + SHA-256 API keys, key rotation, `X-API-Key` filter
- [x] **Phase 5:** Core Order & Payment Engine (Idempotency, Strategy Pattern Processors, Pessimistic Locking, Sealed DTOs)
- [x] **Phase 5.5:** PCI-DSS Scoped Card Vault & Tokenization (Luhn check + AES-256-GCM encryption)
- [ ] **Phase 6:** Double-Entry Ledger, Refunds, Settlements, Signed Webhooks
- [ ] **Phase 7:** Python ML Fraud Detection Service & Smart Routing
- [ ] **Phase 8:** Merchant Dashboard, Hosted Checkout UI & Admin Panel

---

## Local Setup

### Prerequisites
- Java 21 (JDK 21)
- Docker & Docker Compose
- Maven

### Run Locally
1. **Start PostgreSQL:**
   ```bash
   docker compose up -d