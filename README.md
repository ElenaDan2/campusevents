# Campus Events

An Android app for browsing and signing up to student campus events in Galați. It started as a university course project and covers the main storage and UI techniques of Android development in one app.

> **Demo notice:** the events, names and registrations are sample data created for the project.

## Features

- **Event list and details**: event details open in a Fragment, with price, seats, date, indoor/outdoor type and location.
- **Filtering**: filter events by minimum price, maximum price and indoor only, with input validation.
- **Registration**: sign up to an event and save the registration in a file in internal storage or in the Downloads folder.
- **Bookings in JSON**: add, read and delete bookings stored in a JSON file.
- **SQLite database**: two linked tables (events and participants) with full create, read, update and delete.
- **Google Maps**: a map with all events as markers, plus directions to an event from the user's current location.
- **Five languages**: Romanian, English, French, German and Spanish, selectable from the app.

## Screenshots

| Events | Event details |
|---|---|
| ![Events](screenshots/1-evenimente.png) | ![Event details](screenshots/2-detalii.png) |

| Map | Database |
|---|---|
| ![Map](screenshots/3-harta.png) | ![Database](screenshots/4-baza-de-date.png) |

## Tech stack

Java 11, Android SDK (min 24, target 36), SQLite, JSON, Fragments, RecyclerView/ListView, Google Maps SDK for Android, Gradle (Kotlin DSL).

## Run locally

1. Clone the repository and open it in Android Studio.
2. Get a Google Maps API key (Maps SDK for Android) from the Google Cloud console.
3. Copy `local.properties.example` to `local.properties` and set `MAPS_API_KEY` to your key. Android Studio adds the `sdk.dir` line to this file by itself.
4. Sync Gradle and run the app on an emulator or a device.

The map screen needs the key. The rest of the app works without it.
