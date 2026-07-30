<div align="center">
  <a href="README.md">🇷🇺 <b>Русский</b></a> | <a href="README_EN.md">🇬🇧 <b>English</b></a>
</div>

<br/>

<div align="center">
  <h1>🎬 MovieSearchApp — Clean Architecture & Live Flow Inspector</h1>
  <p>
    <b>Мой проект по практике Clean Architecture на Android: поиск фильмов через OMDb API с наглядной визуализацией работы слоёв прямо на экране.</b>
  </p>

  <!-- Блок бэйджей -->
  <img src="https://img.shields.io/badge/Kotlin-2.0.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Android%20SDK-API%2034-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android SDK"/>
  <img src="https://img.shields.io/badge/Architecture-Clean%20Architecture-blue?style=flat-square" alt="Clean Architecture"/>
  <img src="https://img.shields.io/badge/Network-Retrofit%20%2B%20Gson-orange?style=flat-square" alt="Retrofit"/>
  <img src="https://img.shields.io/badge/Async-Executor%20%2F%20Callbacks-yellow?style=flat-square" alt="Executor"/>
</div>

---

## 📱 Превью проекта

<div align="center">
  <img src="https://repository-images.githubusercontent.com/1236464495/30e1cc9d-c276-4ca3-ba5d-2e210d400ce1" alt="MovieSearchApp Clean Architecture Preview" width="680"/>
  <br/>
  <i>* Интерактивная панель в реальном времени показывает, как запрос проходит через слои UI ➔ Domain ➔ Data</i>
</div>

---

## 💡 О проекте

Изначально я создавал это приложение как небольшую учебную практику по работе с сетью (Retrofit + OMDb API), чтобы просто искать фильмы и выводить их списком.

Сейчас, изучая тему **Clean Architecture**, я решил полностью переработать архитектуру проекта: выстроил чёткие границы между слоями (`data`, `domain` и `ui`), настроил правильное направление зависимостей и изолировал всю бизнес-логику так, чтобы она не зависела от Android SDK или сетевых библиотек.

Кроме стандартного рефакторинга, мне захотелось сделать **наглядную визуализацию** того, как чистая архитектура работает «под капотом». Для этого я добавил прямо на главный экран интерактивную панель (**Live Flow Tracker**). Теперь при каждом поиске можно вживую наблюдать, как сигнал проходит по цепочке `UI ➔ Domain ➔ Data`, а в отдельной шторке логов посмотреть, в каких потоках выполняются задачи и как преобразуются модели данных.

---

## 🔥 Что было сделано при рефакторинге

1. **Разделение на слои (Dependency Rule)**:
   - Слой **Domain** (`com.artspb.moviesearchapp.domain`) написан на чистом Kotlin и не знает про `Retrofit`, `Gson`, `Context` или `View`.
   - Сетевые модели (`MovieDto`, `MoviesSearchRequest/Response`) изолированы внутри слоя **Data** (`com.artspb.moviesearchapp.data`) и маппятся в чистые бизнес-модели (`Movie`) перед передачей дальше.
2. **Интерактивный HUD-инспектор архитектуры**:
   - На главном экране под строкой поиска добавлена панель `[📱 UI] ➔ [⚙️ Domain] ➔ [🌐 Data] ➔ [✨ Mapping]`.
   - В момент поиска индикаторы загораются фирменными цветами по мере прохождения сигнала через каждый слой.
3. **Журнал событий (Live Flow Log)**:
   - По нажатию на кнопку **`[ 📋 Лог (N) ]`** снизу выезжает шторка (`BottomSheetDialog`), где видно детальную историю выполнения запроса:
     - **Слой и класс**: Какой именно компонент сработал (`RetrofitNetworkClient`, `MoviesRepositoryImpl`, `MoviesInteractorImpl`, `MoviesActivity`).
     - **Потоки**: Наглядно видно, что сеть работает в фоновом потоке (`pool-1-thread-X`), а UI обновляется строго на главном потоке (`main`).
     - **Маппинг данных**: Можно посмотреть, какие DTO пришли от сервера (`MoviesSearchResponse`) и во что они превратились для слоя представления (`List<Movie>`).
4. **Управление потоками и Callback-паттерн**:
   - Слой **Data** (`RetrofitNetworkClient`) делает синхронный запрос (`execute()`), оставаясь в текущем потоке.
   - Слой **Domain** (`MoviesInteractorImpl`) отвечает за создание фонового потока через `ExecutorService (Executors.newCachedThreadPool)`.
   - Слой **UI** получает результат через callback (`MoviesConsumer`) и безопасно переключает обновление на главный поток через `runOnUiThread`.
5. **Локатор зависимостей (`Creator`)**:
   - `MoviesActivity` не создает репозитории или сетевой клиент напрямую. Все зависимости собираются в объекте `Creator`, а в UI возвращается только чистый интерфейс `MoviesInteractor`.
6. **Безопасное хранение API-ключа**:
   - Ключ от OMDb API вынесен в файл `local.properties` и подключается через `BuildConfig.OMDB_API_KEY`, чтобы не хардкодить секреты в исходном коде.

---

## 🏗 Структура проекта

```
com.artspb.moviesearchapp
├── data                            # СЛОЙ DATA (Работа с сетью, DTO и реализация репозитория)
│   ├── dto
│   │   ├── MovieDto.kt             # Сетевая модель с аннотациями @SerializedName
│   │   ├── MoviesSearchRequest.kt  # DTO-запрос
│   │   ├── MoviesSearchResponse.kt # DTO-ответ от OMDb API
│   │   └── Response.kt             # Базовый ответ с кодом результата (resultCode)
│   ├── network
│   │   ├── IMDbApi.kt              # Retrofit-интерфейс к OMDb API
│   │   ├── NetworkClient.kt        # Абстракция сетевого клиента
│   │   └── RetrofitNetworkClient.kt# Реализация NetworkClient (синхронный execute)
│   └── MoviesRepositoryImpl.kt     # Реализация репозитория и маппинг DTO ➔ Domain
├── domain                          # СЛОЙ DOMAIN (Чистая бизнес-логика, 0% Android/Retrofit)
│   ├── api
│   │   ├── MoviesRepository.kt     # Интерфейс репозитория
│   │   └── MoviesInteractor.kt     # Интерфейс интерактора + MoviesConsumer (callback)
│   ├── impl
│   │   └── MoviesInteractorImpl.kt # Реализация интерактора с запуском в фоновом Executor
│   └── models
│       └── Movie.kt                # Чистая модель фильма
├── ui                              # СЛОЙ UI (Presentation: Activity, адаптеры, HUD-инспектор)
│   ├── movies
│   │   ├── MoviesActivity.kt       # Главный экран (поиск, HUD, вызов Interactor)
│   │   ├── MoviesAdapter.kt        # Адаптер списка фильмов
│   │   └── MovieViewHolder.kt      # ViewHolder карточки фильма (Glide)
│   ├── poster
│   │   └── PosterActivity.kt       # Экран деталей фильма (принимает чистую модель Movie)
│   └── inspector
│       ├── ArchitectureFlowMonitor # Монитор сбора событий от слоёв
│       ├── ArchitectureBottomSheetDialog # Шторка с таблицей шагов архитектурного потока
│       ├── ArchitectureFlowAdapter # Адаптер для отображения логов
│       ├── FlowStep.kt             # Модель шага (слой, поток, детали, payload)
│       └── LayerType.kt            # Перечисление слоёв с цветами
└── Creator.kt                      # Локатор зависимостей (Dependency Locator)
```

---

## 🚀 Как запустить проект

1. **Клонируйте репозиторий**:
   ```bash
   git clone https://github.com/Artem-SPb/MovieSearchApp.git
   cd MovieSearchApp
   ```
2. **Получите бесплатный API-ключ OMDb**:
   - Зарегистрируйтесь на сайте [omdbapi.com/apikey.aspx](https://www.omdbapi.com/apikey.aspx) и получите бесплатный ключ (`FREE - 1,000 daily limit`).
3. **Добавьте ключ в `local.properties`**:
   - Откройте или создайте файл `local.properties` в корне проекта.
   - Пропишите свой ключ в формате:
     ```properties
     OMDB_API_KEY=YOUR_API_KEY
     ```
4. **Запустите проект в Android Studio**:
   - Соберите и запустите приложение на эмуляторе или реальном устройстве (Android 8.0+ / API 26+).
   - Введите название фильма на английском (например: `Inception`, `Matrix`, `Batman`, `Interstellar`) и нажмите **«Найти»**.
   - Наблюдайте, как индикаторы слоёв переключаются в реальном времени, и открывайте **Лог слоёв** для изучения потоков и маппинга!

---

## 👨‍💻 Автор

**Artem (Artem-SPb)**
- GitHub: [@Artem-SPb](https://github.com/Artem-SPb)

---

<div align="center">
  <p>⭐ Если вам понравился этот проект и реализация визуального Flow Inspector — буду очень рад вашей звезде на GitHub!</p>
</div>
