# Grama-Yatri v2.0 🚀 (Enterprise Upgrade)

I have successfully restructured your application to support production-level features matching Namma BMTC. The core architecture is now deeply integrated with **Google Maps Compose**, **Firebase Auth**, and **Firebase Cloud Messaging**. 

Here is what has been implemented and what you need to do next to see it live!

---

## 🛠️ What Was Updated in the Codebase

### 1. New Database Architecture
I updated the Kotlin Data Models to support the massive feature expansion:
*   **User Profiles**: `userId`, `name`, `phone`, `trustScore`, and `favoriteStops`.
*   **Alerts Table**: A new `Alert` data class (Types: `DELAY`, `CANCEL`, `CROWD`).
*   **Geospatial Stops**: The `Stop` model now includes `lat` and `lng`.
*   **Map Polylines**: The `Route` model now stores Google Maps encoded polylines.

### 2. UI / UX Redesign
*   **Bottom Navigation**: The entire app was re-scaffolded. `MainActivity.kt` now has a sleek `NavigationBar` with `Home`, `Map`, `Alerts`, and `Profile` tabs.
*   **Authentication Flow**: A brand new `LoginScreen.kt` was added to handle Phone Number OTP requests and Verification.
*   **Google Maps Screen**: I wrote `MapScreen.kt` using modern Compose wrappers for Google Maps. It dynamically parses the coordinates from your stops and drops Markers indicating exact ETA statuses.

### 3. Dependencies
The `build.gradle.kts` file has been upgraded with:
*   `firebase-auth-ktx` (For OTP)
*   `firebase-messaging-ktx` (For Push Notifications)
*   `maps-compose` & `play-services-maps` (For the interactive map)
*   `material-icons-extended` (For modern Bottom Navigation iconography)

---

## 🛑 Action Required: Enabling Third-Party APIs

Because I am an AI, I cannot generate secret API keys on your behalf. To make the newly injected code work without crashing, you must do the following:

### 1. Enable Google Maps API
1. Go to the [Google Cloud Console](https://console.cloud.google.com/).
2. Create a project and enable the **Maps SDK for Android**.
3. Generate an API Key.
4. Open `app/src/main/AndroidManifest.xml`.
5. Find the `meta-data` tag I injected and replace `"YOUR_GOOGLE_MAPS_API_KEY_HERE"` with your actual key.

### 2. Enable Firebase Phone Authentication
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Under **Authentication**, go to **Sign-in Method**.
3. Enable **Phone**. 
4. *(Note: You will need to add your SHA-1/SHA-256 fingerprint in the Project Settings for OTP to work on physical devices).*

### 3. Enable Push Notifications (FCM)
For the "Bus Delayed" notifications to push to offline devices, you need Cloud Functions or a simple backend script to trigger FCM payload sends when a user updates the database. The client-side Gradle dependencies are already hooked up!

---

## 💡 Edge Cases Handled Conceptually
*   **Offline Mode**: Firebase Realtime Database is naturally offline-capable. Once `setPersistenceEnabled(true)` is initialized, the ETAs will reflect the last known cached sync.
*   **Trust Score Algorithm**: The structure is laid out. Currently, pings just take the user's name. In future iterations, `FirebaseRepository` can compare the `userId` to their `trustScore` before appending the ping!
