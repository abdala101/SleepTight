# SleepTight

SleepTight is a futuristic, sci-fi themed Android application designed to help users (like a younger brother) stay off their phones at bedtime. It locks the screen at a scheduled time with a cool, cyber-styled overlay that is difficult to bypass.

## 🚀 Features

- **Scheduled Lock**: Automatically triggers a lock screen overlay at a specific time (e.g., 11:45 PM) using Android's `WorkManager`.
- **Futuristic UI**:
    - **Sci-Fi Clock**: Large, glowing clock using the **Orbitron** font.
    - **Dynamic Charging Effect**: Cool rotating "fire" rings (Cyan and Purple) that appear when the phone is charging.
    - **Supercharge Mode**: When the battery reaches 100%, the rings spin faster and turn solid Green.
    - **Battery Status**: Real-time battery percentage display with a tech dashboard feel.
- **Strict Lockdown**:
    - **Immersive Mode**: Hides the status bar (notifications/settings) and navigation bar (home/back buttons).
    - **Persistent Lock**: Aggressively re-applies immersive mode if the user tries to swipe down the status bar.
    - **Touch Blocking**: Prevents accidental touches from reaching system elements.
- **Secret Unlock**:
    - **Hidden PIN Input**: The PIN boxes are black and blend into the background until activated.
    - **Secret Gesture**: The PIN input is revealed only after a secret 5-tap gesture on a specific part of the screen (the "Right Eye").
    - **Reverse Time PIN**: The unlock code is a dynamic sequence based on the current time in reverse (e.g., if it's 22:05, the PIN is 5022).

## 🛠️ Built With

- **Jetpack Compose**: For the entire futuristic UI and animations.
- **WorkManager**: For reliable background scheduling.
- **Foreground Service**: To maintain the overlay even when the app is in the background.
- **Material 3**: For modern Android design components.

## 🎨 Design Language

- **Clock**: Orbitron Bold (Futuristic/Dashboard)
- **PIN**: Rajdhani SemiBold (Technical/Geometric)
- **Text**: Inter Regular (Clean/Readable)
- **Accent Colors**: Cyan (#00E5FF) and Purple (#D500F9)

## 🔒 Security Note

This app uses the `SYSTEM_ALERT_WINDOW` permission to display over other apps. It is intended for personal/family use to encourage healthy sleep habits.
