# Dev-Collab Android

The Android app of Dev-Collab, a place where developers and designers share projects, find teammates and work together. Made for a Mobile App Development course.

The app uses the same server and database as the [Dev-Collab website](https://github.com/abdullahlatiff/Dev-Collab), so accounts and data are shared.

## Features

- Register, log in and stay logged in
- Home feed: posts with photos, likes, comments, bookmarks and drafts
- Explore projects with search and filters
- Create a project in 5 steps, with a cover, screenshots and files
- Join requests and a team workspace: task board, task list, meetings and activity
- Direct and group chats, and notifications
- Buy projects (simulated payment), orders, refunds and file downloads
- Profiles, follow and report
- Ask AI assistant
- Admin screens for admins
- Offline mode: shows the data saved on the phone
- Dark and light theme

## Built with

| Part | Technology |
|---|---|
| Language and screens | Kotlin, XML layouts, View Binding, Material Components |
| Structure | ViewModel, LiveData, coroutines, Navigation component |
| Network | Retrofit, OkHttp, Gson |
| Database on the phone | SQLite (`SQLiteOpenHelper`) |
| Pictures and Markdown | Coil, Markwon |
| Tests | JUnit, MockWebServer, Espresso |
| Server (separate project) | Node.js, Express, MongoDB |

## How the code is organised

Every feature uses the same 4 layers:

```
Fragment / Activity  ->  ViewModel  ->  Repository  ->  ApiService (Retrofit)
                                            |
                                            +------->  LocalData (SQLite)
```

The code is in `app/src/main/java/com/devcollab/app`:

| Folder | What is in it |
|---|---|
| `ui/` | One folder for each screen |
| `repository/` | Gets data from the server, or from SQLite when offline |
| `network/` | The connection to the server and the login cookie |
| `database/` | The SQLite tables and the code that saves and reads them |
| `models/` | Data classes |
| `utils/` | Small helpers |

## The two databases

- **MongoDB** is on the server and holds the shared data.
- **SQLite** is on the phone. The app saves a copy of what it loads there automatically, and also keeps post drafts.

## How to run it

You need Android Studio and a phone or emulator with Android 8.0 or newer.

The server is online on Railway, so the app only needs internet.

1. Open this project in Android Studio and wait for the Gradle sync.
2. Connect the phone by USB, or start an emulator.
3. Press Run.

To make an APK file for other phones: Build > Generate App Bundles or APKs > Generate APKs.

### With a server on the computer

1. Start the Dev-Collab server. It runs on port 5000.
2. Change `BASE_URL` in `network/ApiClient.kt` to `http://localhost:5000/api/`.
3. Connect the phone by USB and run `adb reverse tcp:5000 tcp:5000`. On an emulator, use `http://10.0.2.2:5000/api/` instead.

## Tests

```
gradlew testDebugUnitTest
gradlew connectedDebugAndroidTest
```

The first command runs on the computer. The second one needs a connected phone or emulator.
"# Dev-Collab-Mobile-APP" 
