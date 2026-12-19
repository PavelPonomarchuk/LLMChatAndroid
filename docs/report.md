# Отчёт о реализации приложения LLM Chat

Дата: 2026-12-12
Проект: `/Users/user/AndroidStudioProjects/LLMChat`
План: `.gigacode/plans/1797071649125-curious-cactus.plan.md`

## 1. Итог

Приложение реализовано полностью согласно требованиям `docs/features.md`, `docs/common.md`, `docs/tech.md`, `docs/api.md` и уточнениям из `docs/questions.md`.

Статус сборки:
- `./gradlew :app:assembleDebug` — **BUILD SUCCESSFUL**
- `./gradlew :app:lintDebug` — **BUILD SUCCESSFUL**
- Артефакт: `app/build/outputs/apk/debug/app-debug.apk`

Объём кода: 60 Kotlin-файлов, ~2480 строк в `app/src/main/java`.

## 2. Реализованная функциональность

### Splash
- Системный splash (`androidx.core:core-splashscreen`): тема `Theme.LLMChat.Starting` с фоном `@color/splash_background` (#4F46E5) и брендовой иконкой `@drawable/ic_splash_logo`, `postSplashScreenTheme` = `Theme.LLMChat`; в `MainActivity` вызывается `installSplashScreen()` до `super.onCreate()`.
- Экран с названием «LLM Chat» на фирменном градиенте.
- Параллельно с показом (минимум 2 секунды) читаются сохранённые креды; даже если они загрузились раньше, splash остаётся 2 с.
- После завершения — переход на экран входа или список чатов (стек очищается).

### Экран входа/регистрации
- Две формы (логин, пароль) и две кнопки — «Вход» и «Регистрация».
- Пустые поля подсвечиваются без отправки запроса.
- Ответ 200 со статусом `Error` → показывается текст из поля `message` api с кнопкой «Попробовать ещё раз» (кнопка возвращает пустую форму).
- Прочие 4xx/5xx и сетевые ошибки → «Что-то пошло не так» с той же кнопкой.
- Успех → креды (`user_id` + токен) сохраняются в защищённом хранилище, открывается список чатов.
- На время запроса кнопки дизейблятся (инлайн-прогресс).

### Список чатов
- Тулбар «LLM Chat» и кнопка «Выход» (с диалогом подтверждения, разлогин чисто локальный).
- Скроллящийся список чатов (title из api), порядок — как отдаёт сервер.
- Прибитая снизу (не скроллится) кнопка «Новый чат».
- Лоадер при загрузке, стейт ошибки с «Попробовать ещё раз», пустое состояние «Пока нет чатов».
- Загрузка выполняется при каждом входе на экран (включая возврат из чата).
- При 403 — разлогин.

### Экран чата
- Тулбар: кнопка «назад» слева; тайтл — название чата из истории (в одну строку, с обрезкой), либо «Новый чат» (для нового чата тайтл не меняется).
- Новый чат открывается без запроса сообщений и без лоадера — пустой список.
- Существующий чат: лоадер и загрузка истории сообщений при каждом открытии; сообщения сортируются по времени.
- Сообщения: пузыри, вопросы справа, ответы LLM слева, текст + форматированное время.
- Многострочное поле ввода с иконкой-«самолётиком»; отправка по иконке.
- При отправке вопрос добавляется в список, показывается анимированная заглушка «Думаю…» (переливающийся градиент); ввод и кнопка отправки дизейблятся до получения ответа.
- Первое сообщение нового чата уходит в `POST /chats/chat/new` (из ответа запоминается `chat_id`), последующие — в `POST /chats/chat/send`.
- При ошибке отправки заглушка и вопрос удаляются, текст возвращается в поле ввода (без отдельного баннера); при 403 — разлогин.
- Автоскролл к последнему сообщению при загрузке и после ответа.
- Пустое состояние «Здесь пока пусто».

### Обработка ошибок и сессия
- Единый стейт ошибки на каждом экране с запросом к api.
- 403 → удаление кредов и переход на экран входа, который становится единственным в стеке (аппаратная кнопка «назад» не возвращает в приложение).
- 401 → общая ошибка «Что-то пошло не так» (по уточнению из `questions.md`).
- Ошибки на экране авторизации никогда не приводят к разлогину.

## 3. Архитектура

Чистая архитектура с разделением `data / domain / presentation`, MVVM без use-case-интеракторов (маппинг под UI — в presentation).

- **domain** — модели (`Credentials`, `Chat`, `Message`, `SentMessage`), типы результата (`DataResult`, `AppError`, `AuthResult`, `SessionStatus`) и интерфейсы репозиториев (`AuthStorageRepository`, `AuthRepository`, `ChatRepository`).
- **data** — DTO с `@SerialName` (snake_case ↔ camelCase), Retrofit-api, репозитории, защищённое хранилище.
- **core/network** — interceptor'ы и единая обработка ответов/ошибок.
- **di** — Dagger 2 (чистый, KSP), один app-level `@Singleton AppComponent`, ViewModel-ы создаются в Compose через `viewModel { ... }`.
- **presentation** — экраны (`feature/splash|auth|chats|chat`), на каждый экран `sealed interface XState` (Loading/Content/Error), переиспользуемые компоненты в `presentation.ds`, навигация `navigation-compose`, тема.

### Защищённое хранилище
- DataStore Preferences + Tink: AES-256-GCM, ключ keyset в SharedPreferences, мастер-ключ в Android Keystore (`AndroidKeysetManager`).
- In-memory кэш кредов с обновлением при инициализации/сохранении/удалении.
- Интерфейс репозитория содержит методы из ТЗ (`isAuthorized`, `saveCredentials`, `getCredentials`, `removeCredentials`) плюс `loadCredentials()` и `sessionStatus` (DataStore асинхронный).

### Сеть
- Базовый URL `http://10.0.2.2:8080/` (эмулятор), cleartext разрешён в манифесте.
- `AuthInterceptor` добавляет `Authorization: Bearer <token>` при наличии кредов.
- `LlmTimeoutInterceptor` повышает read-timeout до 120 с для `/chats/chat/new` и `/chats/chat/send`; базовые таймауты 20/30/30 с.
- `apiCall` централизованно маппит коды и исключения: 403 → `Forbidden`, 401 → `Unauthorized`, прочие 4xx/5xx → `Http`, `IOException` → `Network`.

## 4. Технический стек

Compose (Material 3), navigation-compose, Retrofit + kotlinx.serialization converter, OkHttp, Dagger 2 (KSP), kotlinx.serialization, kotlinx.coroutines/Flow, DataStore Preferences, Tink (`tink-android`), AndroidX ViewModel/Lifecycle.

Дополнительно согласованы и добавлены: `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`, `material-icons-extended`, `okhttp logging-interceptor` (только в debug-сборке), `core-splashscreen` (системный splash).

## 5. Нюансы конфигурации сборки

- AGP 9.5.3 использует встроенный Kotlin 2.2.10, поэтому плагин `kotlin.android` **не** подключается; добавлены только `kotlin-serialization` и `ksp`.
- KSP 2.2.10-2.0.2 (согласован с Kotlin). Чтобы KSP мог регистрировать сгенерированные исходники при встроенном Kotlin, в `gradle.properties` добавлен `android.disallowKotlinSourceSets=false`.
- Включены `buildConfig` (для `BuildConfig.BASE_URL` и `DEBUG`) и `buildFeatures.compose`.
- В манифест добавлены `INTERNET`, `usesCleartextTraffic="true"`, `android:name=".LLMChatApplication"`, `allowBackup="false"` (keyset Tink не восстанавливается без мастер-ключа Keystore).
- Форматирование времени — через `SimpleDateFormat("dd.MM.yy HH:mm")` в таймзоне устройства (без `java.time` из-за minSdk 24).
- Иконки приложения: адаптивная (`mipmap-anydpi-v26`, фон `#4F46E5` + белая «искра», есть `monochrome`), легаси-векторы `mipmap-anydpi` для API 24–25; шаблонные `.webp` робота удалены. Палитра совпадает с системным splash.

## 6. Структура (основное)

```
LLMChatApplication.kt, MainActivity.kt
core/network/            ApiConfig, AuthInterceptor, LlmTimeoutInterceptor, ApiCall
data/remote/             LLMChatApi, dto/*
data/mapper/             DtoMappers
data/storage/            KeysetCrypto, CredentialsLocalSource
data/repository/         AuthStorageRepositoryImpl, AuthRepositoryImpl, ChatRepositoryImpl
domain/model|repository/ модели и интерфейсы репозиториев
di/                      AppComponent, NetworkModule, DataModule
presentation/            App.kt, navigation/, theme/, common/, ds/, feature/*
```

## 7. Проверка

Что проверено:
- Компиляция и сборка debug-APK.
- Android Lint без ошибок.

Что не проверено в этом окружении:
- Ручной проход по приложению на эмуляторе с API на `http://10.0.2.2:8080` (в окружении нет `adb`/запущенного эмулятора). Сценарий проверки описан в плане (`installDebug` → splash → вход/регистрация → список → чат → ответ LLM → разлогин/403).
- Реальный сетевой обмен с api (в т.ч. наличие поля `chat_id` в ответах `/new` и `/send`).

## 8. Затраты

### Время
Оценка по меткам времени файлов и логам сборки (сессия 2026-12-12):
- Анализ документации и составление вопросов (`docs/questions.md`): ~16:20–16:39.
- Планирование (файл плана): ~16:39–16:53.
- Реализация кода и отладка сборки: ~16:53–17:24 — **≈ 30 минут**.
- Итого сессия (анализ → рабочая сборка): **≈ 45–65 минут**, из них чистая реализация — около 30 минут.

### Токены
Точный подсчёт токенов недоступен: инструменты не предоставляют метрику расхода, а вывод языковой модели не измеряется автоматически. Ориентировочная оценка по объёму работы (анализ 4 файлов ТЗ и ответов, отдельный субагент планирования, ~60 файлов кода, ~2480 строк, несколько прогонов сборки/lint с выводом логов) — **порядка 150–250 тыс. токенов** на всю сессию. Значение приблизительное и не является точной метрикой.
