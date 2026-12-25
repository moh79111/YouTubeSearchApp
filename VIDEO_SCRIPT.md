# Walkthrough Video Script — YouTube Video Search

**Target duration:** 3–5 minutes  
**Language:** English  
**Audience:** Instructor (Ibrahim O. Kaware) and classmates  
**Recommended format:** 1080p screen recording with clear microphone narration

---

## Recording Preparation (Before You Start)

1. Build and run the app on an Android emulator or physical phone with internet access.
2. Make sure `local.properties` contains a working `youtube.api.key` and the YouTube Data API v3 is enabled.
3. Close unnecessary apps and turn on *Show taps* (**Settings → Developer options → Show taps**) so button presses are visible.
4. Keep the phone in portrait orientation and set screen brightness high.
5. Record with OBS Studio, Windows Game Bar, or Android Studio's **Screen Recorder** in the *Running Devices* window.

---

## Script

### 0:00 – 0:35 | Application Introduction

> "Hello, my name is [Your Name], and this is my walkthrough for Assignment 2: the **YouTube Video Search** Android application, built for Mobile App Development 2 with Instructor Ibrahim O. Kaware."
>
> "The app is written in Java with XML layouts and AndroidX. It uses Retrofit with Gson for asynchronous calls to the YouTube Data API v3, Glide for loading and caching thumbnails, and a CardView-based RecyclerView to present results. The color scheme is red, white, and dark gray, with an original layout rather than a copy of the official YouTube app."
>
> "Here is the main screen. At the top we have the header, a search box with a Search button, and two dropdowns for extra-credit sorting and duration filtering. Below that are the loading indicator, status area, and the results list."

*Action:* Show the welcome screen with the prompt "Enter a keyword above to start searching YouTube videos."

---

### 0:35 – 1:20 | Entering a Search Query & Displaying Results

> "Let's perform a search. I will type `android development` into the EditText and tap the red Search button. You can also press the Search or Enter key on the keyboard — I will demonstrate that too."
>
> "Notice the circular red ProgressBar appears while Retrofit performs the request in the background, so the UI thread never freezes. Once the response arrives, the progress bar disappears and the RecyclerView fills with video cards."

*Action:* Type `android development`, tap **Search**, briefly show the ProgressBar, then show loaded results. Optionally repeat once with the keyboard's Search action.

> "Each card shows a thumbnail loaded with Glide, the video title, the channel name and formatted publish date, and a short preview of the description. If a thumbnail cannot load, a placeholder image is displayed instead. Tapping any card opens that video."

*Action:* Point to each part of one card. Optionally tap a card and return.

---

### 1:20 – 1:55 | Scrolling Through the RecyclerView

> "The request asks YouTube for up to 25 videos. Let's scroll down through the RecyclerView to verify smooth scrolling and recycled CardViews. Each item keeps its spacing, readable typography, and cached thumbnail."

*Action:* Slowly scroll down through several cards and back to the top.

---

### 1:55 – 2:40 | Sorting and Filtering (Extra Credit)

> "Now let's demonstrate the extra-credit features. The first dropdown controls the YouTube API `order` parameter: Relevance, View count, Rating, and Upload date. The second controls `videoDuration`: Any duration, Short for under four minutes, Medium for four to twenty minutes, and Long for over twenty minutes."
>
> "When I select **Upload date**, the app automatically re-runs the search and displays the newest videos first."

*Action:* Select **Upload date** in the Sort dropdown, wait for the refreshed results, and point out the change.

> "Now I will set Duration to **Short**. You can see that only short videos are returned, and changing a dropdown cancels any previous in-flight request so we never get conflicting results."

*Action:* Select **Short (< 4 min)** in the Duration dropdown and show the refreshed list. Then reset both dropdowns to Relevance / Any duration.

---

### 2:40 – 3:05 | Empty Input Handling

> "Next, let's clear the search field and press Search without typing anything. The app validates the input before making any network call and shows a friendly message: 'Please enter a search keyword before searching.'"

*Action:* Clear the EditText, tap **Search**, hold on the empty-input message for a few seconds.

---

### 3:05 – 3:30 | No-Results Behavior

> "Now let's search for a very unusual phrase that should not match any videos, for example `xyzqwerty99887766`. The request succeeds with an empty items list, and the status view clearly explains that no videos were found and suggests trying different keywords or filters."

*Action:* Type the nonsense query, tap **Search**, display the no-results state.

---

### 3:30 – 4:10 | Network Error Handling

> "To test offline behavior, I will enable Airplane Mode and tap Search again. The app checks connectivity with `ACCESS_NETWORK_STATE` before sending a request and displays: 'No internet connection. Please check your Wi-Fi or mobile data and try again.'"
>
> "If the connection drops during a request, Retrofit's failure callback shows a clear network-failure message instead of crashing. The progress bar is always hidden when a request ends."

*Action:* Turn on Airplane Mode, tap Search, show the no-internet message, then turn Airplane Mode back off.

---

### 4:10 – 4:40 | API Key / Quota Error Handling & Closing

> "The app also handles API-level errors gracefully. For example, if the key in `local.properties` is missing or invalid, or the YouTube API quota is exceeded, the error body from YouTube is parsed and translated into a clear, actionable message for the user."
>
> "That concludes the walkthrough of the YouTube Video Search app, including search, RecyclerView display, sorting, filtering, and all required error states. Thank you for watching."

*Action:* Optionally demonstrate the missing-key message (if your key is intentionally removed during recording) or show the code in Android Studio where `local.properties` feeds `BuildConfig.YOUTUBE_API_KEY`. End with the app's home screen.

---

## Recording the Walkthrough

**Option A — OBS Studio (recommended, desktop)**
1. Install [OBS Studio](https://obsproject.com/) and select **Window Capture** (Android Studio emulator window) or **Display Capture**.
2. Add an **Audio Input Capture** source for your microphone and do a quick test recording.
3. Set *Output → Recording Format* to **MP4** (H.264 / AAC) at 1080p, 30 fps.
4. Press **Start Recording**, follow the script above, then **Stop Recording**.
5. Watch the video once to confirm audio and visuals are clear, then trim dead air if needed.

**Option B — Android Studio Built-in Screen Recorder**
1. Open the *Running Devices* tool window with the emulator running.
2. Click the **Screen Recorder** icon (or **More → Record Screen**), choose microphone audio, and start recording.
3. Interact with the app while narrating, then stop and save the MP4.

**Option C — Windows Game Bar**
1. Press `Win + Alt + R` while the emulator window is focused; enable the microphone toggle in the Game Bar widget.
2. Press `Win + Alt + R` again to stop. The clip is saved under `Videos\Captures`.

**Tips**
- Speak slowly and pause 2–3 seconds after each tap so the state change is visible.
- Keep the recording between 3 and 5 minutes; avoid showing your API key on screen.
- If you demonstrate the missing/invalid key state, do **not** display the real key in Android Studio.

---

## Uploading to Google Drive with a Shareable Link

1. Go to [drive.google.com](https://drive.google.com) and sign in.
2. Click **+ New → File upload** (or drag the MP4 into the Drive window).
3. Wait for the upload to finish.
4. Right-click the uploaded video → **Share** (or click the **Share** button).
5. Under **General access**, change **Restricted** to **Anyone with the link**.
6. Set the role to **Viewer** and click **Copy link**.
7. Paste the shareable link into your assignment submission (or in your README / LMS submission comment).
8. Verify the link in an incognito/private browser window to make sure it opens without signing in.

> **Privacy reminder:** Never include `local.properties`, your API key, or a screen recording that shows your key in the public GitHub repository or the shared Drive link.
