# YouTube Video Search (Android / Java)

An Android app for searching YouTube videos using the YouTube Data API v3. Results are displayed in a RecyclerView with a thumbnail (Glide), title, description, channel title, and publish time.

## Requirements
- Android Studio with JDK 17
- Internet connection
- YouTube Data API v3 enabled in a Google Cloud project

## API key setup
1. Open the project in Android Studio and let Gradle sync.
2. Open the project's `local.properties` file (in the project root).
3. Add this line, keeping the existing `sdk.dir` line:
   `YOUTUBE_API_KEY=PASTE_YOUR_API_KEY_HERE`
4. Replace the value with the API key supplied for the assignment.
5. Sync and run the app.

The key is read into `BuildConfig` and `local.properties` is ignored by Git. Do not publish API keys in a public repository. Restrict the key in Google Cloud Console to the YouTube Data API v3 and suitable application restrictions.

## Features
- Search using the Search button or keyboard search action
- YouTube Data API v3 request (`part=snippet`, `type=video`, `maxResults=10`)
- RecyclerView result list
- Glide thumbnail loading and caching
- ProgressBar while loading
- Empty input, empty results, missing key, HTTP/API errors, and network failure handling
- Network request runs on a background executor, not the main thread

## Run
Open this folder in Android Studio, configure the API key as above, sync Gradle, then run on an emulator or Android device with internet access.
