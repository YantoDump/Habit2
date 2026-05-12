# HabitSync - Social Habit Tracker

## Project Overview
**HabitSync** is a modern social habit tracking application built with Kotlin and Jetpack Compose. It allows users to build better habits through accountability and social interaction. Users can track their daily progress, maintain streaks, and follow friends to see their activity.

### Core Features
- **Authentication**: Secure login and registration using Firebase Authentication.
- **Home Feed**: Real-time social feed showing habit completions from followed users.
- **Habit Management**: Create, view, and mark habits as complete.
- **Streak System**: Automatic calculation of daily streaks to keep users motivated.
- **Social Interaction**: Follow and unfollow other users to build a support network.
- **Notifications**: Stay updated with likes, new followers, and streak milestones.
- **Profile**: Personal dashboard showing total habits, active streaks, and public habit list.

## Architecture
The project follows the **MVVM (Model-View-ViewModel)** architecture pattern combined with the **Repository Pattern**.

- **Model**: Data classes representing the application's domain (User, Habit, FeedEntry, etc.).
- **View (Compose UI)**: Declarative UI components that react to state changes.
- **ViewModel**: Manages UI state using `StateFlow` and handles business logic by interacting with repositories.
- **Repository**: Abstracts data sources (Firebase Realtime Database) and provides a clean API to the ViewModels.

## Folder Structure
- `data/model/`: Contains all data models used in the app.
- `data/repository/`: Contains classes that handle data operations from Firebase.
- `ui/screens/`: Individual screen composables.
- `ui/theme/`: Material 3 theme definitions (Color, Type, Shape).
- `viewmodel/`: ViewModels for each feature area.
- `navigation/`: Navigation routes and the NavGraph definition.
- `utils/`: Utility classes like the `Resource` wrapper for network states.

## Firebase Integration
- **Firebase Authentication**: Handles user identity.
- **Firebase Realtime Database**: Stores all application data in a JSON structure.
- **Real-time Listeners**: The app uses `ValueEventListener` converted into Kotlin `Flow` to provide instant UI updates when data changes in the cloud.

## Habit System Logic
- **Streaks**: Streaks are incremented upon daily completion. The system prevents multiple completions on the same day.
- **Privacy**: Users can toggle habits between public and private. Public habits trigger entries in the social feed.

## Implementation Details
- **Jetpack Compose**: Used for a fully declarative UI.
- **State Management**: `StateFlow` in ViewModels ensures the UI is always in sync with the latest data.
- **Navigation**: `Navigation Compose` manages the transitions between screens and handles the bottom navigation bar.
- **Image Loading**: `Coil` is used for efficient image rendering (avatars).
