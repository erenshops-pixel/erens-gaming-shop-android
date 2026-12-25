# Eren's Gaming Shop — Native Android

Production-oriented native Android client for the existing Eren's Shop Flask service. This project is separate from the website and Telegram bot. It does not bundle or modify any database.

## Current integration

- Base URL: `https://eren-shop.cc.cd/` (`app/build.gradle.kts`, `API_BASE_URL`)
- Session login: `POST /auth/login`
- Registration: `POST /auth/register`
- Session status: `GET /auth-status`
- Account, wallet, deposits, orders: `GET /api/me`
- Catalog: `GET /api/catalog/games`, `GET /api/catalog/products?game=...`
- Price preview: `POST /api/catalog/quote`
- Purchase: `POST /api/order`
- Game Player ID verification: `POST /api/check-id` (same authenticated website endpoint; no new backend route)
- Logout: `POST /logout`

The app persists the backend-issued Flask session cookie in private app storage so a signed-in user can reopen the app without signing in again. The client does not impose its own 72-hour timer: `/api/me` is used to validate the session and the backend remains the authority for session expiry. If the backend rejects or expires the session, the app returns to the login screen.

## Build

Open this directory in Android Studio (JDK 17, Android SDK 35) and run the `app` configuration. Or push to GitHub and run **Actions → Build Eren's Gaming Shop APK**. The workflow uploads `app-debug.apk` as an artifact.

For a Play Store or public release, configure a release signing keystore through secure GitHub Actions secrets and add a release build type. Do not commit keystores, passwords, API keys, or bot tokens.

## Important integration notes

- Registration and login behavior follow the current Flask endpoints. The current `/auth/register` endpoint registers and signs in immediately; it does not expose an OTP step in that route.
- Catalog and checkout use the existing website's live product, quote, and order APIs, including each offer's required fulfillment fields. Server-side validation and wallet charging remain on Flask.
- The app deliberately does not create a second user database or store wallet balances locally.
- Wallet screens currently display balances and history returned by `/api/me`; MMK/USDT deposit submission is not implemented in this Android client yet.
- The native Check ID screen mirrors the website game list, mini game images, Player ID / Zone ID rules, and provider result states. The existing backend session cookie is reused for verification.
- Confirm the domain and backend availability before release. `cc.cd` is currently the configured HTTPS host.
