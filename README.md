# YouTube Video Search

A complete Android application for searching YouTube videos using the **YouTube Data API v3**. Built as Assignment 2 for *Mobile App Development 2* (Instructor: Ibrahim O. Kaware).

---

## 1. Project Overview

**YouTube Video Search** lets a user type a keyword (or press the keyboard's Search action) and browse up to 25 matching videos in a smooth `RecyclerView`. Each result card displays the video thumbnail (loaded and cached with Glide), title, description, channel name, and readable publish date. The app also supports extra-credit sorting and duration filtering, and handles loading, empty, and error states with clear user-friendly messages.

The interface uses an original red / white / dark-gray design (not a clone of the official YouTube app) and adapts to different screen sizes.

---

## 2. Assignment Information

| Item | Detail |
| --- | --- |
| Course | Mobile App Development 2 |
| Assignment | Assignment 2: YouTube Video Search App |
| Instructor | Ibrahim O. Kaware |
| Language | Java |
| UI | XML layouts, AndroidX, RecyclerView, CardView |
| API | YouTube Data API v3 (`search.list`) |

---

## 3. Application Features

**Mandatory features**
- `EditText` search field, **Search** button, and keyboard `IME_ACTION_SEARCH` support.
- Retrofit asynchronous call to `https://www.googleapis.com/youtube/v3/search` with:
  - `part=snippet`, `type=video`, `q=<user query>`, `maxResults=25`, `key=<API key>`
  - plus extra-credit `order` and `videoDuration` parameters
- Custom `RecyclerView.Adapter` and `ViewHolder` with CardView-based video rows showing:
  - Video title (HTML entities decoded)
  - Video description (cleaned, 3-line preview)
  - Publish time formatted as e.g. `May 10, 2024`
  - Channel title
  - Thumbnail loaded and cached with Glide, with a placeholder on loading or failure
- `ProgressBar` shown while fetching, hidden on success or failure.
- Duplicate/conflicting request prevention (in-flight call is cancelled and a new search cannot start while loading).
- Clear messages for: empty input, no internet, network failure, no results, missing/invalid API key, quota exceeded, unexpected responses.
- `INTERNET` and `ACCESS_NETWORK_STATE` permissions.
- API key read from `local.properties` (`YOUTUBE_API_KEY`, also accepts `youtube.api.key`) via `BuildConfig.YOUTUBE_API_KEY` and Retrofit — never hardcoded in source or committed to GitHub.
- Tapping a video card opens the video in YouTube / browser (bonus convenience).

**Extra-credit features**
- **Sort by** (`order` parameter): Relevance (`relevance`), View count (`viewCount`), Rating (`rating`), Upload date (`date`).
- **Duration** (`videoDuration` parameter): Any duration (omitted), Short (`short`, < 4 min), Medium (`medium`, 4–20 min), Long (`long`, > 20 min).
- Both are `Spinner` dropdowns; changing either automatically refreshes results for the current query.

---

## 4. Technologies Used

- **Java 17** (Android Gradle Plugin 9.4.1, Gradle 9.6.0)
- **AndroidX**: AppCompat 1.7.0, RecyclerView 1.3.1, CardView 1.0.0, ConstraintLayout 2.1.4
- **Material Components** 1.12.0
- **Retrofit** 2.11.0 + **converter-gson** 2.11.0 + **OkHttp** 4.12.0
- **Gson** 2.11.0
- **Glide** 4.16.0 (+ annotation processor)
- **YouTube Data API v3**

---

## 5. Project Structure

```text
YouTubeSearchApp/
├── .gitignore                      # Excludes build outputs, local.properties, IDE files, secrets
├── README.md                       # This file
├── VIDEO_SCRIPT.md                 # 3-5 minute walkthrough script + recording/upload guide
├── build.gradle                    # Root Gradle file (AGP version)
├── settings.gradle                 # Repositories and module inclusion
├── gradle.properties               # Gradle/JVM settings
├── gradlew / gradlew.bat           # Gradle Wrapper scripts
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties
├── local.properties                # LOCAL ONLY (gitignored): sdk.dir + youtube.api.key
└── app/
    ├── build.gradle                # App dependencies, SDK versions, BuildConfig API key
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml     # Permissions + MainActivity declaration
        ├── java/com/example/youtubevideosearch/
        │   ├── activities/
        │   │   └── MainActivity.java          # UI, search flow, loading & error states
        │   ├── adapters/
        │   │   └── VideoAdapter.java          # RecyclerView adapter + ViewHolder + Glide
        │   ├── models/
        │   │   ├── VideoItem.java             # Video + nested id/snippet/thumbnails
        │   │   ├── YouTubeSearchResponse.java # Root API response
        │   │   └── YouTubeErrorResponse.java  # API error body model
        │   ├── network/
        │   │   ├── YouTubeApiService.java     # Retrofit @GET interface
        │   │   └── RetrofitClient.java        # Retrofit/OkHttp singleton
        │   └── utils/
        │       ├── NetworkUtils.java          # Connectivity check
        │       ├── DateFormatUtils.java       # ISO-8601 -> readable date
        │       └── ApiErrorUtils.java         # HTTP errors -> friendly messages
        └── res/
            ├── layout/
            │   ├── activity_main.xml          # Main screen
            │   └── item_video.xml             # Video CardView row
            ├── drawable/                      # Buttons, placeholders, status & launcher vectors
            ├── mipmap-anydpi/                 # Legacy launcher icons (API 23-25)
            ├── mipmap-anydpi-v26/             # Adaptive launcher icons (API 26+)
            └── values/
                ├── colors.xml                 # Red, white, dark gray palette
                ├── strings.xml                # Labels, spinner options, messages
                └── themes.xml                 # App theme
```

---

## 6. Installation Instructions

1. Install **Android Studio** (Ladybug or newer; this project was built with Android Studio 2026 / AGP 9.4.1 / Gradle 9.6.0).
2. Ensure the **Android SDK Platform 37** and **Android SDK Build-Tools 36.0.0** are installed via *SDK Manager*.
3. Clone or unzip the project into a folder and open it in Android Studio (**File → Open**).
4. Wait for Gradle sync to finish.

---

## 7. API Key Configuration

The API key is **never** committed to the repository. It is read from `local.properties`:

1. In Google Cloud Console, enable **YouTube Data API v3** and create an API key (or use the instructor's key).
2. Create (or edit) `local.properties` in the **project root** and add:

   ```properties
   sdk.dir=C\:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk
   YOUTUBE_API_KEY=YOUR_API_KEY_HERE
   ```

   Android Studio usually creates `sdk.dir` automatically; you only need to append the `YOUTUBE_API_KEY` line (the legacy name `youtube.api.key` is also accepted). No quotes are needed.
3. Click **Sync Project with Gradle Files** (or rebuild) so `BuildConfig.YOUTUBE_API_KEY` is regenerated.

> **Security note:** `local.properties` is listed in `.gitignore`. Never paste your key into Java/XML files or commit it to GitHub. Restrict the key in Google Cloud Console (application restrictions + API restrictions) before publishing.

---

## 8. Running the Application

**In Android Studio**
1. Select an emulator or a physical Android device (API 23 or higher) with internet access.
2. Click **Run ▶** (or *Run → Run 'app'*).

**From the command line (optional)**

```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.youtubevideosearch/.activities.MainActivity
```

**Quick usage**
1. Enter a keyword such as `android development` and tap **Search** (or press Enter / the keyboard Search key).
2. Scroll the result cards; tap a card to open the video.
3. Change **Sort by** or **Duration** to refine results.
4. Try an empty query, an uncommon keyword (no results), airplane mode (no internet), or an unset key to see the error states.

---

## 9. Screenshots

Screenshots captured from the `Pixel_9` emulator (Android 15 / API 35) are in [`docs/screenshots/`](docs/screenshots/):

| State | Image |
| --- | --- |
| Welcome / initial screen | `docs/screenshots/01-welcome.png` |
| Search results list (`android development`) | `docs/screenshots/02-results.png` |
| Empty input error | `docs/screenshots/03-empty-input.png` |
| Missing API key error | `docs/screenshots/04-api-key-error.png` |
| No internet error | `docs/screenshots/05-no-internet.png` |
| Sorting & filtering dropdowns | `docs/screenshots/06-sort-filter.png` |
| Invalid API key error (HTTP 400 from YouTube) | `docs/screenshots/07-invalid-key-error.png` |
| No results for an uncommon keyword | `docs/screenshots/08-no-results.png` |

*(Replace these with fresh captures from your own device before submission if you change the UI or use a different screen size.)*

---

## 10. Testing Notes

**Build & unit tests (executed):** `clean assembleDebug assembleRelease lintDebug testDebugUnitTest` all pass with 0 errors (6 local JUnit tests for date formatting and YouTube JSON mapping; 12 minor lint version-advisory warnings).

**All 7 manual scenarios executed on `Pixel_9` (Android 15 / API 35) with the instructor's key:**
1. **Successful video search:** `android development` returned video cards with decoded titles, descriptions, channel names, formatted dates, and Glide thumbnails.
2. **Scrolling through search results:** vertical swipe loads further cards smoothly; tapping a card opens the video in the YouTube app.
3. **Empty search input:** shows `Please enter a search keyword before searching.` (keyboard Search/Enter action also verified).
4. **No results:** uncommon keyword shows `No videos found for ...`.
5. **Network failure / no internet:** airplane mode shows `No internet connection...`; an invalid key produced a real YouTube HTTP 400 parsed into the invalid-key message; missing key shows the configuration message.
6. **API error handling:** `ApiErrorUtils` maps `quotaExceeded`, invalid key, 400/401/403/404/429/5xx, and malformed responses to friendly messages.
7. **Sorting and filtering:** switching **Sort by** to `View count` and **Duration** to `Short (< 4 min)` automatically refreshed results with the corresponding API parameters.

No crashes or uncaught exceptions appeared in logcat during any test.
