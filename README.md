# Rick and Morty App

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore-DD2C00?logo=firebase&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-35D66F)

An Android app for exploring the characters of the Rick and Morty universe, built with Kotlin and Jetpack Compose. Each character appears on a "Portal License" card that flips over when tapped. Users can create an account to keep their favorites and profile.

[Screenshots](#screenshots) · [Features](#features) · [Tech stack](#tech-stack) · [Architecture](#architecture) · [Technical details](#technical-details) · [Tests](#tests) · [Setup](#setup)

## Screenshots

| Home | Character list | Back of the card |
|:---:|:---:|:---:|
| <img src="screenshots/home.png" width="230" alt="Home screen"> | <img src="screenshots/characters.png" width="230" alt="Character list"> | <img src="screenshots/card-details.png" width="230" alt="Card flipped to show details"> |

| Favorites | Profile | Avatar selection |
|:---:|:---:|:---:|
| <img src="screenshots/favorites.png" width="230" alt="Favorites screen"> | <img src="screenshots/profile.png" width="230" alt="Profile screen"> | <img src="screenshots/edit-profile.png" width="230" alt="Edit profile screen with avatars"> |

## Features

**Characters**
- The next page loads automatically as you scroll.
- Search runs against the API and starts once you stop typing.
- Tapping a card flips it in 3D to show the character's type, origin and location.
- Loading, empty and error states each have their own view, and failed requests can be retried.

**Account and profile**
- Sign in with email and password or with a Google account.
- Password rules are checked off as you type during sign-up.
- Choose a username and a character avatar.

**Favorites**
- Favorites are saved to the user's account, and changes show up on screen right away.
- The heart icon updates immediately and reverts if saving fails.

## Tech stack

| Area | Used |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, ViewModel, StateFlow |
| Async | Kotlin Coroutines, Flow |
| Networking | Retrofit, OkHttp, Gson |
| Images | Coil 3 |
| Authentication | Firebase Authentication, Credential Manager |
| Storage | Cloud Firestore |
| Crash reporting | Firebase Crashlytics |
| Testing | JUnit 4, kotlinx-coroutines-test |

## Architecture

The app follows MVVM. Screens render the state exposed by the ViewModels, while network and Firebase code stays in its own classes.

```mermaid
flowchart LR
    UI["Compose screens"] -->|user actions| VM["ViewModels"]
    VM -->|UI state| UI
    VM --> API["CharacterApi<br/>(Retrofit)"]
    VM --> REPO["Repositories"]
    UI -->|sign-in and sign-up| AUTH["AuthRepository"]
    REPO --> AUTH
    API --> RM["Rick and Morty API"]
    AUTH --> FA["Firebase Auth"]
    REPO --> FS["Cloud Firestore"]
```

```text
com.example.rickandmortyapp
├── api          Retrofit interface and OkHttp client
├── auth         Sign-in, sign-up and password rules
├── favorites    Favorites stored in Firestore
├── model        API and favorite models
├── profile      Profile data and avatar list
├── ui           Compose screens and theme
├── viewmodel    CharacterViewModel, ProfileViewModel
└── MainActivity.kt
```

## Technical details

**Search.** The app does not send a request for every letter. It waits 500 ms with `debounce` and cancels the running request when the text changes, so a late response can never overwrite newer results.

**Pagination.** The next page is requested as the user nears the end of the list. If it fails, the current list stays on screen and only that page is retried.

**3D card.** The flip uses `rotationY` and `cameraDistance` inside `graphicsLayer`. The front and back swap at 90 degrees, which keeps the text from appearing mirrored.

**Session state.** Firebase's auth listener is converted to a Flow with `callbackFlow`. Profile and favorites follow that Flow, so the data changes along with the signed-in account.

**Data access.** Firestore rules let each user read and write only their own profile and favorites. See [`firestore.rules`](firestore.rules).

## Tests

`CharacterViewModel` has 11 unit tests. They run against a fake API and need no internet connection. They cover delayed search, cancellation of outdated requests, pagination and retrying after an error.

```bash
./gradlew testDebugUnitTest
```

## Setup

**You need:** Android Studio, JDK 21 and a free Firebase project.

1. Clone the project:

   ```bash
   git clone https://github.com/zeynepbayramm/RickAndMortyApp.git
   ```

2. In the [Firebase console](https://console.firebase.google.com), register an Android app with the package name `com.example.rickandmortyapp`. Google sign-in also needs your machine's SHA-1 fingerprint, which you can print with:

   ```bash
   ./gradlew signingReport
   ```

   If this fails because `google-services.json` is missing, register the app without the SHA-1, complete step 5, then add the fingerprint and download the file again.

3. Under Authentication, enable **Email/Password** and **Google**.
4. Create a Firestore database and publish the rules in `firestore.rules`.
5. Download `google-services.json` and place it in the `app/` folder.
6. Open the project in Android Studio and run it.

`google-services.json` is not included in this repository, and the project will not build without it.

## Roadmap

- Dependency injection with Hilt
- Offline character list with Room
- Running the tests on every commit with GitHub Actions

## Credits

Character data and images come from the [Rick and Morty API](https://rickandmortyapi.com). This is an unofficial fan project made for learning. All rights to Rick and Morty belong to their respective owners.
