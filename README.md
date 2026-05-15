# Kutira-Kone: Zero-Waste Fabric Exchange App

## 📱 App Overview
Kutira-Kone is an Android platform specifically designed for rural tailors and artisans to exchange leftover fabric scraps. This helps reduce textile waste while enabling access to low-cost materials.

## 🛠 Features Implemented
1. **User Authentication**: Login/Signup flow built with Supabase GoTrue Auth.
2. **Fabric Listing**: Visually appealing grid of fabrics near the user.
3. **Upload Functionality**: Mandatory photo upload. Images are saved to a Supabase Storage Bucket, and metadata is saved to a Supabase Postgres Database.
4. **Search/Filters**: Distance-based filtering limiting visible scraps to a 5km radius, plus material filters.
5. **Map Browsing**: OpenStreetMap (OSMDroid) integration displaying available fabrics geographically. Completely free and requires no API keys!
6. **Swap/Buy Options**: Trading and buying pieces triggers a system push-notification!
7. **Design Ideas**: In-app educational section for upcycling scraps into items like masks and bags.

---

## 🚀 Setup & Build Instructions

### Prerequisites
- Android Studio (Giraffe or newer recommended)
- Java 17

### Supabase Setup
1. Create a free account and project at [Supabase](https://supabase.com/).
2. Enable Email Auth in `Authentication -> Providers`.
3. Create a Postgres Table named `fabrics` matching the fields in `Fabric.kt`.
4. Create a public Storage Bucket named `fabrics`.
5. Open `app/src/main/java/com/kutirakone/data/SupabaseSetup.kt` in Android Studio.
6. Replace `YOUR_SUPABASE_PROJECT_URL` and `YOUR_SUPABASE_ANON_KEY` with your actual Supabase credentials found in your Project Settings > API.

### Build & Run
1. Open the directory `c:\Users\Administrator\kutrikone` in Android Studio.
2. Sync the project with Gradle files.
3. Connect a physical Android device or start an emulator.
4. Click the **Run** button (▶) in Android Studio to build and deploy the APK.
5. Grant location permissions when prompted to enable the 5km radius filtering and map functionality.

## 📁 Architecture Summary
- **UI Architecture**: Standard Bottom Navigation with Fragments. Uses ViewBinding for safe UI interaction.
- **Data Architecture**: Supabase Kotlin SDK using Ktor handles remote Auth, Postgres DB reading/writing, and Storage!
- **Location**: `FusedLocationProviderClient` combined with `osmdroid` for entirely free, open-source mapping and coordinate calculations.
