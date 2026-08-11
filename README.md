# Bloom — Your Little Growth Garden 🌸🪴

**Bloom** is a cute, beginner-friendly Android application built with **Kotlin** and **Jetpack Compose** that turns studying, daily habits, and personal goals into a flourishing virtual garden!

---

## 📚 Comprehensive Beginner Tech Guide

### 1. Android UI with Jetpack Compose
- **Declarative UI**: Jetpack Compose allows developers to describe UI screens using Kotlin functions marked with `@Composable`.
- **Material Design 3 (M3)**: Built with soft pastel nature-inspired colors, cards (`Card`), progress bars (`LinearProgressIndicator`), floating action buttons (`FloatingActionButton`), and bottom navigation (`NavigationBar`).

### 2. Firebase Integration
- **Cloud Backend**: Provides authentication, real-time database, and file storage without needing to manage dedicated server infrastructure.

### 3. Firebase Authentication
- **User Identity**: Supports email/password registration and login (`FirebaseAuth.getInstance().createUserWithEmailAndPassword()`).
- **Guest Mode Fallback**: Provides guest access so students can test features offline without credentials.

### 4. Firestore CRUD Operations
- **Data Collections**: Stores user tasks, habits, garden states, and profiles in Firestore document collections.
- **CRUD Lifecycle**:
  - **Create**: `.collection("tasks").document(id).set(task)`
  - **Read**: Reactive `StateFlow` streams.
  - **Update**: Re-saving modified objects (e.g. toggling task completion, awarding XP).
  - **Delete**: `.collection("tasks").document(id).delete()`

### 5. Firebase Storage
- **Media Uploads**: Stores user profile avatars and garden snapshots in Cloud Storage buckets (`storage.reference.child("profiles/$uid/avatar.jpg").putFile(uri)`).

### 6. REST APIs & HTTP Requests
- **Public REST API**: Integrates the Open-Meteo Weather API (`https://api.open-meteo.com/v1/forecast`).
- **Retrofit & Moshi**: Performs asynchronous HTTP requests, parses raw JSON responses into strongly-typed Kotlin DTOs (`OpenMeteoResponse`), and updates UI state dynamically.

### 7. Gemini API Integration
- **AI Study Mentor ("Ask Bloom")**: Calls Google's Gemini 3.5 Flash model (`POST https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent`).
- **Use Cases**: Offers instant study plans, code explanations (e.g., recursion), and procrastination recovery steps.

### 8. API Key Security Best Practices
- **No Hardcoded Keys**: API keys are securely managed via the **Secrets panel in AI Studio** and `.env` files.
- **BuildConfig Injection**: Injected at compile-time via `BuildConfig.GEMINI_API_KEY` to prevent credentials from being exposed in public code repositories.

### 9. Android Notifications & Cloud Messaging (FCM)
- **Local Reminders**: Uses Android `NotificationChannel` and `NotificationManager` to send habit streak and watering alerts.
- **FCM Architecture**: Ready for cloud-triggered push notifications via `FirebaseMessagingService`.

### 10. Application Architecture (MVVM)
- **Model-View-ViewModel**:
  - **UI Layer**: Jetpack Compose screens (`HomeScreen`, `TasksScreen`, `GardenScreen`, `ProgressScreen`, `ProfileScreen`).
  - **ViewModel**: `BloomViewModel` holds state in `StateFlow` and handles business logic.
  - **Repository Layer**: `AuthRepository`, `FirestoreRepository`, `WeatherRepository`, `GeminiRepository`, and `StorageRepository` encapsulate data operations.

---

## 🚀 Quick Features Overview

- 🏠 **Home Dashboard**: View current virtual plant, weather widget with REST API explanation, today's tasks, XP, and streak.
- 📋 **Tasks & Habit Tracker**: Create, edit, complete, and delete goals & daily habits. Completing tasks awards XP to evolve your plant.
- 🪴 **Virtual Garden**: Interactive plant care (Watering 💧, Feeding 🧪), growth evolution (Sprout ➔ Seedling ➔ Blooming Flower), and achievement badges.
- 📊 **Progress Screen**: Weekly XP bar chart, habit consistency score, and category progress bars.
- 👤 **Gardener Profile**: Customize avatar presets, track member stats, and manage sign-out.
- 🌸 **Ask Bloom AI**: Floating AI mentor for study advice powered by Gemini!
