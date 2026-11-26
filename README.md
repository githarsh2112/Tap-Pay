# Tap-Pay


**TapPay** is an offline-capable NFC payment system. A sender phone pays a receiver phone over NFC even when neither has internet. Each payment is signed on the device and stored locally, then synced to the server when connectivity returns. The server verifies and settles it.

The repository has two parts:

| Folder | What it is | Tech |
|---|---|---|
| [`Tap_Pay/`](./Tap_Pay) | Backend REST API | Java 21, Spring Boot, PostgreSQL, Flyway, JWT |
| [`TapPayFrontend/`](./TapPayFrontend) | Android app | Kotlin, Jetpack Compose, Room, WorkManager, Retrofit |

---

## How it works

1. A user registers, logs in, and gets a JWT.
2. The user registers their phone as a **device**. An ECDSA key pair is generated in the Android Keystore.
3. The user tops up their **wallet** and reserves part of the balance as an **offline limit**.
4. To pay, the sender phone reads the receiver phone over NFC (Reader Mode and Host Card Emulation). The sender signs the transaction with the device key.
5. The transaction is saved in the local Room database queue.
6. When the phone is online, WorkManager sends the queue to `POST /api/sync/transactions`.
7. The server validates each transaction and either settles it or rejects it with a reason.

### Server-side validation

Each synced transaction is rejected with one of these reasons if it fails a check:

`INVALID_SIGNATURE`, `DUPLICATE_NONCE`, `INVALID_DEVICE`, `USER_INACTIVE`, `RECEIVER_NOT_FOUND`, `INVALID_AMOUNT`, `OFFLINE_LIMIT_EXCEEDED`, `TRANSACTION_EXPIRED`, `INSUFFICIENT_BALANCE`, `INVALID_TIMESTAMP`

---

## Features

**Backend**
- User registration and login with BCrypt password hashing and JWT authentication
- Role-based access (`/api/admin/**` requires the `ADMIN` role)
- Wallets with balance and offline-reserve management
- Device registration, activation and deactivation
- Transactions with nonce replay protection and signature verification
- Batch sync of offline transactions, with settlement records and audit logs
- Admin dashboard, user, device, transaction and audit-log endpoints
- Flyway database migrations
- Swagger UI for API docs
- Unit tests for the main services

**Android app**
- Login and register
- Wallet dashboard
- Pay flow (NFC Reader Mode) and Receive screen (Host Card Emulation)
- Transaction history
- Device profile
- Admin dashboard
- Android Keystore ECDSA signing
- Room offline queue with WorkManager sync
- Retrofit client that adds the JWT header

---

## Project structure

```
.
├── Tap_Pay/                     # Spring Boot backend
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/tap_pay/   # controllers, services, entities, repositories
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── db/migration/V1__create_tap_pay_tables.sql
│       └── test/java/com/example/tap_pay/   # unit tests
│
└── TapPayFrontend/              # Android app
    └── app/src/main/java/com/example/tappay/
        ├── ui/          # Compose screens and view model
        ├── nfc/         # HCE service and NFC reader
        ├── data/        # Retrofit API, Room database, repository
        ├── sync/        # WorkManager sync worker and scheduler
        └── security/    # Keystore signing, device identity, session store
```

---

## Getting started

### Prerequisites

- JDK 21
- PostgreSQL
- Android Studio, with an Android 8.0+ (API 26+) device or emulator
- Two NFC-enabled phones to try the NFC payment

### 1. Run the backend

Create the database:

```sql
CREATE DATABASE tap_pay;
```

Set the environment variables (the app reads them from `application.properties`):

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/tap_pay` |
| `DB_USERNAME` | Database user | none (required) |
| `DB_PASSWORD` | Database password | none (required) |
| `JWT_SECRET` | Secret used to sign JWTs | none (required) |

Start the server:

```bash
cd Tap_Pay
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=your_long_random_secret
./mvnw spring-boot:run
```

Flyway creates the tables on first start. The API runs on `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

Run the tests:

```bash
./mvnw test
```

### 2. Run the Android app

1. Open the `TapPayFrontend/` folder in Android Studio.
2. Let Gradle sync.
3. Set the backend address in `app/build.gradle.kts` (`API_BASE_URL`):
   - Emulator: `http://10.0.2.2:8080/` (default)
   - Physical phone: `http://<your-computer-LAN-IP>:8080/`
4. Run the app.

For a physical phone, the phone and computer must be on the same network and port 8080 must be reachable. The dev build uses plain HTTP.

---

## API overview

All endpoints except `/api/auth/**` and Swagger need an `Authorization: Bearer <token>` header.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Wallets | `POST` and `GET /api/wallets/user/{userId}`, `POST .../balance/add`, `.../balance/deduct`, `.../offline/reserve`, `.../offline/release` |
| Devices | `POST /api/devices/user/{userId}/register`, `GET /api/devices/{deviceId}`, `GET .../active`, `PUT .../deactivate` |
| Transactions | `POST /api/transactions`, `GET /api/transactions/{id}`, `GET .../sender/{id}`, `GET .../receiver/{id}`, `GET .../status/{status}` |
| Sync | `POST /api/sync/transactions` |
| Admin | `GET /api/admin/dashboard`, `/users`, `/devices`, `/transactions`, `/audit-logs`, plus activate and deactivate for users and devices |

The full, current list is in Swagger UI.

---

## Database

Flyway migration `V1__create_tap_pay_tables.sql` creates these tables: `users`, `devices`, `wallets`, `transactions`, `transaction_attempts`, `settlements`, `sync_batches`, `audit_logs`.

---

## Notes

- This is a demo/hackathon NFC transport. Settlement always happens on the server.
- Never commit real values for `DB_PASSWORD` or `JWT_SECRET`. Keep them in environment variables.
- Use HTTPS before any real deployment.
- `TapPayFrontend/BACKEND_FIX_REQUIRED.md` describes an earlier sync DTO problem (`senderDeviceId`). The backend's `TransactionSyncItem` now includes `senderDeviceId`, so make sure the Android `TransactionSyncItem` model sends the real device ID to match.

---

## License

Add a license of your choice (for example MIT).
