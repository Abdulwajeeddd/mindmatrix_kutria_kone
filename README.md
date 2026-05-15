# Kutira-Kone: Zero-Waste Fabric Exchange App

## 📱 App Overview
Kutira-Kone is an Android platform specifically designed for rural tailors and artisans to exchange leftover fabric scraps. This helps reduce textile waste while enabling access to low-cost materials.

## 🛠 Features Implemented
1. **User Authentication**: Login/Signup flow built with Firebase Authentication (Phone Number verification).
2. **Fabric Listing**: Visually appealing grid of fabrics near the user built with Jetpack Compose.
3. **Upload Functionality**: Mandatory photo upload. Images are saved to Firebase Cloud Storage, and metadata is saved to Firebase Firestore Database.
4. **Search/Filters**: Distance-based filtering limiting visible scraps to a 5km radius, plus material filters.
5. **Map Browsing**: OpenStreetMap (OSMDroid) integration displaying available fabrics geographically. Completely free and requires no API keys!
6. **Swap/Buy Options**: Trading and buying pieces triggers a system push-notification!
7. **Design Ideas**: In-app educational section for upcycling scraps into items like masks and bags, powered by Google's Gemini AI!

---

## 🚀 Setup & Build Instructions

### Prerequisites
- Android Studio (Giraffe or newer recommended)
- Java 17

### Firebase & Gemini Setup
1. Create a free account and project at [Firebase](https://console.firebase.google.com/).
2. Enable **Phone Authentication** in `Authentication -> Sign-in method`.
3. Enable **Firestore Database** and **Storage**. Set your security rules to allow read/write for testing.
4. Download the `google-services.json` file from your Firebase project settings and place it in the `app/` directory of this project.
5. Get a **Gemini API Key** from [Google AI Studio](https://aistudio.google.com/app/apikey).
6. Create a file named `local.properties` in the root of the project (if it doesn't exist) and add your key:
   ```properties
   GEMINI_API_KEY=your_actual_api_key_here
   ```

### Build & Run
1. Open the directory `c:\Users\Administrator\kutrikone` in Android Studio.
2. Sync the project with Gradle files.
3. Connect a physical Android device or start an emulator.
4. Click the **Run** button (▶) in Android Studio to build and deploy the APK.
5. Grant location permissions when prompted to enable the 5km radius filtering and map functionality.

## 📁 Architecture Summary
- **UI Architecture**: Fully built with **Jetpack Compose** using the MVVM (Model-View-ViewModel) pattern and Jetpack Navigation.
- **Dependency Injection**: Powered by **Dagger Hilt** for clean architecture and easy testing.
- **Data Architecture**: Uses the official **Firebase Android SDK** to handle remote Auth, Firestore Database, and Storage.
- **Location**: `FusedLocationProviderClient` combined with `osmdroid` for entirely free, open-source mapping and coordinate calculations.
- **AI Integration**: Official `google-generativeai` SDK for integrating Gemini 2.0 Flash for creative craft idea generation.
