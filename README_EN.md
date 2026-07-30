<div align="center">
  <a href="README.md">🇷🇺 <b>Русский</b></a> | <a href="README_EN.md">🇬🇧 <b>English</b></a>
</div>

<br/>

<div align="center">
  <h1>🎬 MovieSearchApp — Clean Architecture & Live Flow Inspector</h1>
  <p>
    <b>My practical Android project showcasing Clean Architecture principles, featuring a real-time interactive flow visualization right on the screen.</b>
  </p>

  <!-- Badge block -->
  <img src="https://img.shields.io/badge/Kotlin-2.0.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Android%20SDK-API%2034-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android SDK"/>
  <img src="https://img.shields.io/badge/Architecture-Clean%20Architecture-blue?style=flat-square" alt="Clean Architecture"/>
  <img src="https://img.shields.io/badge/Network-Retrofit%20%2B%20Gson-orange?style=flat-square" alt="Retrofit"/>
  <img src="https://img.shields.io/badge/Async-Executor%20%2F%20Callbacks-yellow?style=flat-square" alt="Executor"/>
</div>

---

## 📱 Project Preview

<div align="center">
  <img src="https://repository-images.githubusercontent.com/1236464495/30e1cc9d-c276-4ca3-ba5d-2e210d400ce1" alt="MovieSearchApp Clean Architecture Preview" width="680"/>
  <br/>
  <i>* The interactive HUD panel traces the request flow across UI ➔ Domain ➔ Data layers in real time</i>
</div>

---

## 💡 About The Project

Originally, I built this application as a small practice project to get comfortable with networking (Retrofit + OMDb API) and displaying movie search results in a list.

While studying **Clean Architecture**, I decided to refactor the project completely from scratch: I separated the codebase into clear layers (`data`, `domain`, and `ui`), enforced proper dependency direction, and isolated all business logic so that it doesn't depend on the Android SDK or network libraries.

Beyond standard refactoring, I wanted to build a **visual demonstration** of how Clean Architecture actually works under the hood. To achieve this, I integrated an interactive HUD panel (**Live Flow Tracker**) right onto the main screen. Now, whenever you search for a movie, you can watch the request travel through the `UI ➔ Domain ➔ Data` layers in real time, and open a detailed log to inspect thread switching and data model mapping.

---

## 🔥 What Was Done During Refactoring

1. **Layer Separation (Dependency Rule)**:
   - The **Domain layer** (`com.artspb.moviesearchapp.domain`) is written in pure Kotlin and knows nothing about `Retrofit`, `Gson`, `Context`, or `View`.
   - Network models (`MovieDto`, `MoviesSearchRequest/Response`) are strictly encapsulated inside the **Data layer** (`com.artspb.moviesearchapp.data`) and mapped to pure business models (`Movie`) before crossing layer boundaries.
2. **Interactive Architecture HUD**:
   - Docked right below the search bar on the main screen is the `[📱 UI] ➔ [⚙️ Domain] ➔ [🌐 Data] ➔ [✨ Mapping]` indicator.
   - As a search executes, the layer pills light up with vibrant colors to trace the path of the request.
3. **Real-time Flow Log Inspector**:
   - Clicking the **`[ 📋 Log (N) ]`** button opens a bottom sheet (`BottomSheetDialog`) displaying the exact history of the request:
     - **Layer & Component**: Which class triggered (`RetrofitNetworkClient`, `MoviesRepositoryImpl`, `MoviesInteractorImpl`, `MoviesActivity`).
     - **Threads**: Provides visual proof that network requests run on a background thread (`pool-1-thread-X`), while UI updates happen strictly on the main thread (`main`).
     - **Data Mapping**: Shows exactly what came from the server (`MoviesSearchResponse` DTO) and what it was transformed into for the UI (`List<Movie>`).
4. **Thread Management & Callback Pattern**:
   - The **Data layer** (`RetrofitNetworkClient`) executes HTTP requests synchronously (`execute()`), staying on the calling thread.
   - The **Domain layer** (`MoviesInteractorImpl`) is responsible for managing a background thread via `ExecutorService (Executors.newCachedThreadPool)`.
   - The **UI layer** receives the result through a callback (`MoviesConsumer`) and safely posts updates to the main thread (`runOnUiThread`).
5. **Dependency Locator (`Creator`)**:
   - `MoviesActivity` never creates repositories or network clients directly. All dependencies are assembled inside the `Creator` object, exposing only the pure `MoviesInteractor` interface to the UI.
6. **Secure API Key Storage**:
   - The OMDb API key is kept in `local.properties` and loaded through `BuildConfig.OMDB_API_KEY` to avoid hardcoding secrets in source files.

---

## 🏗 Project Structure

```
com.artspb.moviesearchapp
├── data                            # DATA LAYER (Network clients, DTOs, Repository implementations)
│   ├── dto
│   │   ├── MovieDto.kt             # Network DTO with @SerializedName annotations
│   │   ├── MoviesSearchRequest.kt  # DTO request wrapper
│   │   ├── MoviesSearchResponse.kt # DTO response container from OMDb
│   │   └── Response.kt             # Base response class holding resultCode
│   ├── network
│   │   ├── IMDbApi.kt              # Retrofit interface for OMDb API
│   │   ├── NetworkClient.kt        # Abstract network client contract
│   │   └── RetrofitNetworkClient.kt# Retrofit implementation (synchronous execute)
│   └── MoviesRepositoryImpl.kt     # Repository implementation & DTO ➔ Domain mapper
├── domain                          # DOMAIN LAYER (Pure business logic, 0% Android/Retrofit)
│   ├── api
│   │   ├── MoviesRepository.kt     # Repository boundary interface
│   │   └── MoviesInteractor.kt     # Interactor contract + MoviesConsumer callback interface
│   ├── impl
│   │   └── MoviesInteractorImpl.kt # Interactor implementation running tasks on background Executor
│   └── models
│       └── Movie.kt                # Pure domain business model
├── ui                              # UI LAYER (Presentation: Activities, Adapters, HUD Inspector)
│   ├── movies
│   │   ├── MoviesActivity.kt       # Main screen (Search UI, HUD status, Interactor consumer)
│   │   ├── MoviesAdapter.kt        # RecyclerView adapter for movie cards
│   │   └── MovieViewHolder.kt      # ViewHolder loading covers via Glide
│   ├── poster
│   │   └── PosterActivity.kt       # Movie detail screen receiving pure Domain models via Intent
│   └── inspector
│       ├── ArchitectureFlowMonitor # Singleton monitor capturing layer telemetry
│       ├── ArchitectureBottomSheetDialog # Bottom sheet displaying the detailed flow table
│       ├── ArchitectureFlowAdapter # RecyclerView adapter for log entries
│       ├── FlowStep.kt             # Data model for flow telemetry steps
│       └── LayerType.kt            # Layer enum with distinct color coding
└── Creator.kt                      # Dependency Locator (`Creator`)
```

---

## 🚀 Getting Started

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Artem-SPb/MovieSearchApp.git
   cd MovieSearchApp
   ```
2. **Obtain a Free OMDb API Key**:
   - Register at [omdbapi.com/apikey.aspx](https://www.omdbapi.com/apikey.aspx) for a free tier key (`FREE - 1,000 daily limit`).
3. **Add the Key to `local.properties`**:
   - Open or create `local.properties` in the project root directory.
   - Add your API key:
     ```properties
     OMDB_API_KEY=YOUR_API_KEY
     ```
4. **Run in Android Studio**:
   - Open the project in Android Studio, sync Gradle, and run on an emulator or real device (Android 8.0+ / API 26+).
   - Enter an English movie title (e.g., `Inception`, `Matrix`, `Batman`, `Interstellar`) and tap **Search**.
   - Watch the architecture pills light up in real time, and open the **Flow Log** to inspect thread transitions!

---

## 👨‍💻 Author

**Artem (Artem-SPb)**
- GitHub: [@Artem-SPb](https://github.com/Artem-SPb)

---

<div align="center">
  <p>⭐ If you found this project helpful or enjoyed the Live Flow Inspector concept, I'd really appreciate a star on GitHub!</p>
</div>
