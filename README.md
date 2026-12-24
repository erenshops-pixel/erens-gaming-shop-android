# Eren's Gaming Shop — Native Android

Production-oriented native Android client for the existing Eren's Shop Flask service. This project is separate from the website and Telegram bot. It does not bundle or modify any database.

## Current integration

- Base URL: `https://eren-shop.cc.cd/` (`app/build.gradle.kts`, `API_BASE_URL`)
- Session login: `POST /auth/login`
- Registration: `POST /auth/register`
- Session status: `GET /auth-status`
- Account, wallet, deposits, orders: `GET /api/me`
- Catalog: `GET /api/catalog/games`, `GET /api/catalog/products?game=...`
- MMK deposit: multipart `POST /api/deposit`
- USDT deposit request and TxID verification: `POST /api/usdt/request`, `POST /api/usdt/txid`
- Price preview: `POST /api/catalog/quote`
- Purchase: `POST /api/order`
- Logout: `POST /logout`

The app uses an in-memory OkHttp cookie jar to preserve the Flask session cookie while the process is alive. The backend currently issues a 72-hour Flask session; this client does not persist session cookies to disk. If the app process is stopped, the user may need to sign in again.

## Build

Open this directory in Android Studio (JDK 17, Android SDK 35) and run the `app` configuration. Or push to GitHub and run **Actions → Build Eren's Gaming Shop APK**. The workflow uploads `app-debug.apk` as an artifact.

For a Play Store or public release, configure a release signing keystore through secure GitHub Actions secrets and add a release build type. Do not commit keystores, passwords, API keys, or bot tokens.

## Important integration notes

- Registration and login behavior follow the current Flask endpoints. The current `/auth/register` endpoint registers and signs in immediately; it does not expose an OTP step in that route.
- Catalog and checkout use the existing website's live product, quote, and order APIs, including each offer's required fulfillment fields. Server-side validation and wallet charging remain on Flask.
- MMK deposits require a payment screenshot. USDT requests use the server's BEP-20 verification flow.
- The app deliberately does not create a second user database or store wallet balances locally.
- Confirm the domain and backend availability before release. `cc.cd` is currently the configured HTTPS host.
