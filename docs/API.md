# AegisPay API Reference

Base URL: `http://localhost:8080/api/v1`

## Authentication (`/auth`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | Public | Register a new merchant account (`MERCHANT` role) |
| `POST` | `/auth/login` | Public | Authenticate user and receive JWT token |
| `GET` | `/auth/me` | Bearer JWT | Get current authenticated user profile |