# Pro-Fit (Android)

Native Android app in Kotlin and Jetpack Compose, based on the Pro-Fit project report.

## Build the APK
1. Install Android Studio (Hedgehog 2023.1 or newer) from developer.android.com/studio.
2. File > Open, choose this `ProFit` folder. Let Gradle sync finish (it downloads Gradle 8.2 and the libraries).
3. Run on a phone or emulator with the green Run button, or build an APK:
   Build > Build Bundle(s) / APK(s) > Build APK(s). The file is at `app/build/outputs/apk/debug/app-debug.apk`.
4. To install on a phone: enable USB debugging, plug it in, press Run. Or copy the APK to the phone and open it.

## Features
Profile setup, home dashboard (weekly goal ring, streak, steps, water), 11 guided workouts with timers and haptics,
plan calendar with to-dos, weight and weekly charts, 9 badges, calculators (body fat, calories, ideal weight,
jump rope, 1RM), safety guidelines, daily reminder notification, dark/light/auto theme.

## Notes
- minSdk 26 (Android 8.0), target 34. Data is stored on the device (SharedPreferences, JSON).
- Steps use the phone's step-counter sensor. Steps taken before Pro-Fit first runs each day are not counted.
- Firebase login and sync are not included. They need your own Firebase project and google-services.json.
