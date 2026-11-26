# TapPay Android Frontend

Native Android Kotlin + Jetpack Compose client for the TapPay Spring Boot backend.

## Backend contract implemented

- POST /api/auth/register
- POST /api/auth/login
- GET/POST wallet endpoints
- Device registration and activation endpoints
- Transaction creation and history endpoints
- POST /api/sync/transactions
- GET /api/admin/dashboard

## Run

1. Open this folder in Android Studio.
2. Start the Spring Boot backend on port 8080.
3. For the Android Emulator the default base URL is `http://10.0.2.2:8080/`.
4. For a physical phone, change `API_BASE_URL` in `app/build.gradle.kts` to the computer's LAN address, e.g. `http://192.168.1.10:8080/`.
5. Make sure the backend allows the phone to reach port 8080 and cleartext HTTP is acceptable for this development build.
6. Run the app on Android 8+.

## NFC demo

The app contains a Host Card Emulation receiver and a Reader Mode sender. Both phones need NFC. The receiver phone must be the merchant/receiving phone and the sender phone starts the Pay flow.

This is a hackathon/demo NFC transport. Actual settlement remains server-side. Offline payments are stored in Room and synchronized by WorkManager when connectivity returns.

## Important backend limitation

The provided backend's `TransactionSyncItem.senderDeviceId()` returns `senderId`, so the sync request follows the backend's current DTO shape rather than inventing a different field.

The backend currently has permissive request authorization in `SecurityConfig`; JWT is returned by auth but should be tightened before production.

## Generated project contents

- Jetpack Compose UI and navigation
- Login/register
- Wallet dashboard
- Pay flow
- Merchant receive/HCE screen
- Transaction history
- Device profile
- Admin dashboard
- Android Keystore ECDSA signing
- Room offline queue
- WorkManager synchronization
- Retrofit API client with JWT header
- NFC Reader Mode + HCE transport

## Caveat

The backend source supplied with this project contains a sync DTO mismatch documented in `BACKEND_FIX_REQUIRED.md`. Apply that small backend fix before expecting an offline payment to settle through `/api/sync/transactions`.
