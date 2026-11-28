
# AegisPay API Reference

**Base URL:** `http://localhost:8080/api/v1`  
**Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

## Authentication Schemes

| Scheme | Header | Usage |
| :--- | :--- | :--- |
| **Bearer JWT** | `Authorization: Bearer <access_token>` | Merchant Dashboard & Admin endpoints |
| **API Key** | `X-API-Key: sk_test_<key>` | Server-to-server merchant API calls |

---

## 1. Authentication (`/auth`)

| Method | Endpoint | Auth | Status | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | Public | `201` | Register a new merchant user (`MERCHANT` role) |
| `POST` | `/auth/login` | Public | `200` | Authenticate and receive a JWT access token |
| `GET` | `/auth/me` | Bearer JWT | `200` | Fetch current authenticated user profile |

### Example: `POST /auth/register`

```json
{
  "fullName": "Rajnish Kumar",
  "email": "rajnish@example.com",
  "password": "StrongPassword123",
  "phone": "+919876543210"
}
```

---

## 2. Merchant Onboarding & Keys (`/merchants`)

| Method | Endpoint | Auth | Status | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/merchants/onboard` | Bearer JWT | `201` | Create merchant profile (`PENDING` KYC) & generate keys (`secretKeyOnce` shown once) |
| `GET` | `/merchants/me` | JWT or `X-API-Key` | `200` | Fetch business profile, KYC status, and public API key |
| `POST` | `/merchants/me/rotate-keys` | Bearer JWT | `200` | Generate new key pair and invalidate old secret key hash |

### Example: `POST /merchants/onboard`

```json
{
  "businessName": "Aegis Demo Store",
  "businessType": "PRIVATE_LIMITED",
  "panNumber": "ABCDE1234F",
  "gstin": "29ABCDE1234F1Z5"
}
```

---

## 3. Orders (`/orders`)

| Method | Endpoint | Auth | Status | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/orders` | JWT or `X-API-Key` | `201` | Create a new payment order (`amount` in paise) |
| `GET` | `/orders/{orderId}` | JWT or `X-API-Key` | `200` | Fetch a single order owned by the merchant |
| `GET` | `/orders?page=0&size=20` | JWT or `X-API-Key` | `200` | Paginated list of merchant orders (newest first) |

### Example: `POST /orders`

```json
{
  "amount": 49900,
  "currency": "INR",
  "receipt": "rcpt_order_1001",
  "notes": "Pro Plan monthly subscription"
}
```

---

## 4. Payments (`/payments`)

| Method | Endpoint | Auth | Status | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/payments` | JWT or `X-API-Key` | `201` | Initiate payment (requires `Idempotency-Key` header) |
| `GET` | `/payments/{paymentId}` | JWT or `X-API-Key` | `200` | Fetch a single payment owned by the merchant |
| `GET` | `/payments?page=0&size=20` | JWT or `X-API-Key` | `200` | Paginated list of merchant payments (newest first) |

### Example: `POST /payments`

**Header:**
`Idempotency-Key: idem_pay_1001`

**Request Body:**

```json
{
  "orderId": "your-order-uuid",
  "method": "UPI",
  "simulateFailure": false
}
```

---

## Standard Error Format

All 4xx/5xx responses follow a consistent structure:

```json
{
  "timestamp": "2026-11-28T18:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/auth/register",
  "fieldErrors": {
    "email": "Invalid email format"
  }
}
```
