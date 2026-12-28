# AHMAD X AUTO GAMER

Android/Kotlin starter project for a Bubble Shooter automation assistant.

## Current stage
- Android app shell and permission onboarding.
- Accessibility service declaration (user must enable it manually).
- MediaProjection screen-capture consent flow.
- GitHub Actions workflow to build and publish a debug APK artifact.

## Important
This is an initial buildable foundation, **not yet an autonomous player**. Bubble detection, aiming, shot planning, ad-state handling, and real-device testing still need implementation and validation. The app must not click ads, install promoted apps, or interact with Play Store offers.

## Build
GitHub Actions builds a debug APK on pushes to `main` and on manual workflow dispatch.
