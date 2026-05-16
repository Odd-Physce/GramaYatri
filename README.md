# Grama-Yatri Android Application 🚌

Grama-Yatri is a crowdsourced, real-time bus tracking application tailored for rural connectivity. It calculates live ETAs dynamically as users "ping" their current location or the bus's presence at designated stops.

This project uses modern Android development practices: **Kotlin**, **Jetpack Compose** (for minimal, fast UIs), **MVVM Architecture**, and **Firebase Realtime Database**.

---

## 🚀 Setup Instructions

### 1. Pre-requisites
- Android Studio (Iguana or latest)
- JDK 17
- An active Firebase account

### 2. Open the Project
1. Open Android Studio.
2. Select **Open an existing project**.
3. Choose the directory `c:\Users\nithi\GramaYatri-App`.
4. Wait for Gradle sync to complete.

### 3. Firebase Integration
Grama-Yatri relies entirely on Firebase Realtime Database for instant state changes without heavy backend processing. 

1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create a new project named **Grama-Yatri**.
3. Add an Android app to the project with the package name: `com.gramayatri.app`.
4. Download the `google-services.json` file.
5. Place the `google-services.json` file inside the `app/` folder of this project (`c:\Users\nithi\GramaYatri-App\app\google-services.json`).
6. Enable **Firebase Realtime Database** in the Firebase console.
7. Under the **Rules** tab of Realtime Database, set the read/write rules to true for testing purposes:
   ```json
   {
     "rules": {
       ".read": true,
       ".write": true
     }
   }
   ```
   *(Note: For production, please implement Firebase Authentication and restrict write access appropriately)*

---

## 📊 Database Schema & Dummy Data

Since this app dynamically calculates ETAs, it requires a predefined set of routes and stops to function correctly. 

Navigate to your Realtime Database console, click the **three dots** in the top right of the database view, select **Import JSON**, and upload a file with the following structure:

```json
{
  "routes": {
    "route_001": {
      "name": "Kurnool to Dhone (Express)",
      "stops": {
        "stop_1": {
          "name": "Kurnool Bus Stand",
          "order": 1,
          "avgTravelTimeToNext": 15
        },
        "stop_2": {
          "name": "Veldurthi X Roads",
          "order": 2,
          "avgTravelTimeToNext": 20
        },
        "stop_3": {
          "name": "Krishnagiri Village",
          "order": 3,
          "avgTravelTimeToNext": 15
        },
        "stop_4": {
          "name": "Dhone Main Center",
          "order": 4,
          "avgTravelTimeToNext": 0
        }
      }
    },
    "route_002": {
      "name": "Anantapur to Gooty (Local)",
      "stops": {
        "stop_1": {
          "name": "Anantapur Old Stand",
          "order": 1,
          "avgTravelTimeToNext": 25
        },
        "stop_2": {
          "name": "Garladinne",
          "order": 2,
          "avgTravelTimeToNext": 30
        },
        "stop_3": {
          "name": "Gooty Fort",
          "order": 3,
          "avgTravelTimeToNext": 0
        }
      }
    }
  }
}
```

### How the Logic Works:
- **`avgTravelTimeToNext`**: The average time (in minutes) it takes to reach the *next* stop.
- When a user clicks **"UPDATE STATUS"** on the App and selects a stop (e.g., "Veldurthi X Roads"), the App pushes a `ping` object to Firebase.
- The `BusViewModel` instantly calculates:
  - Stops *before* the ping -> marked as **Passed** (Grey).
  - Stop *at* the ping -> marked as **Current** (Green).
  - Stops *after* the ping -> ETA is calculated incrementally using the `avgTravelTimeToNext` properties (Yellow).

---

## 📱 Running the App

1. Connect your Android device or start an Emulator.
2. Click the **Run** button (green play icon) in Android Studio.
3. Once opened:
   - You will see the Route Listing Screen.
   - Click a route to view the vertical timeline of stops.
   - Click the **UPDATE STATUS** floating action button.
   - Select a stop and send a Ping.
   - Watch the UI update the timeline instantly with ETAs!

---

## 💡 Future Enhancements Roadmap (Ready for Expansion)

- **Trust Score System**: The `User` model is already created with a `trustScore`. In future updates, pings from low-score users can be ignored to prevent spam.
- **Offline Caching**: Firebase handles offline persistence out of the box. Simply add `FirebaseDatabase.getInstance().setPersistenceEnabled(true)` in an `Application` class.
- **Multi-language**: All strings are routed through Compose which can easily adapt to `res/values-te/strings.xml` for Telugu, etc.
