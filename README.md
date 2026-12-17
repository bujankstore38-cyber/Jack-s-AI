# Jocks AI — Android + Cloud AI starter

Jocks AI is an independent Android chat app starter with a cloud AI backend.

## What's included
- Android app (Kotlin + Jetpack Compose), dark black/blue UI
- Chat screen and AI Notice screen
- Disclaimer screen/message
- Node.js backend that calls Google Gemini API
- API key stays on the backend (never put it in the APK)

## Requirements
- Android Studio (current stable), JDK 17, Android SDK
- Node.js 20+ for backend
- A Gemini API key from Google AI Studio. The API may have a free quota, but availability, rate limits and terms can change. "Free" does not mean unlimited.

## Run the backend
1. `cd backend`
2. Copy `.env.example` to `.env`
3. Put your key in `GEMINI_API_KEY`
4. `npm install`
5. `npm start`
6. Deploy this backend to a hosting provider that supports Node.js. Configure HTTPS and set `GEMINI_API_KEY` as a server secret.

For local Android emulator testing, the app uses `http://10.0.2.2:3000/`.
For a real phone, change `BASE_URL` in `app/build.gradle.kts` to your backend HTTPS URL.

## Build APK
1. Open this folder in Android Studio.
2. Let Gradle sync and install any requested SDK components.
3. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
4. The debug APK is normally at `app/build/outputs/apk/debug/app-debug.apk`.
5. For distribution, create a signed release build in Build > Generate Signed Bundle / APK.

## Important
- This is a starter project, not a finished production service.
- Cloud AI requires internet and a backend deployment.
- Do not commit `.env`, API keys, user secrets or private signing keys.
- Add authentication, abuse protection, privacy policy, rate limits and database storage before public release.
- The disclaimer is informational; enforce age restrictions and applicable content policies in the product.
