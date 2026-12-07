# PostsApp

Android-приложение на Kotlin для просмотра списка публикаций и детальной информации о них на базе API [JSONPlaceholder](https://jsonplaceholder.typicode.com/).

## Архитектура и стек

- **Архитектура:** MVVM + однонаправленный поток данных (UDF). Состояния экранов описаны через `sealed interface` (`Loading`, `Content`, `Error`), сетевые запросы обёрнуты в `AppResult` через `safeApiCall`, ошибки типизированы в `AppError`.
- **Стек:** Kotlin 2.x, Jetpack Compose (Material 3), Navigation 3, Retrofit + OkHttp + `kotlinx.serialization`, Coroutines, `StateFlow`, `collectAsStateWithLifecycle()`, Hilt (KSP).

## Структура проекта

Проект разделён на общий слой `core`, навигацию и изолированную фичу `feature/posts`:

```text
app/src/main/java/com/example/postsapp/
├── App.kt                     # Инициализация Hilt
├── MainActivity.kt            # Точка входа Compose
├── navigation/                # NavigationKeys, AppNavigation (Navigation 3)
├── core/
│   ├── error/                 # AppError, AppResult
│   ├── network/               # NetworkModule, ApiErrorMapper, safeApiCall
│   └── ui/                    # Тема Material 3 и общие компоненты (LoadingView, ErrorView)
└── feature/posts/
    ├── domain/                # Post, PostsPage, PostRepository
    ├── data/                  # PostApi, PostDto (+ toDomain), PostRepositoryImpl, PostsModule
    └── ui/
        ├── list/              # PostsScreen, PostsViewModel, PostsUiState
        └── detail/            # PostDetailScreen, PostDetailViewModel, PostDetailUiState
```

## Визуальное оформление

Интерфейс выполнен в стиле Material 3 с поддержкой светлой/тёмной темы и `Edge-to-Edge`:
- Список публикаций в виде карточек (`Card` внутри `LazyColumn`) с заголовком и кратким превью текста.
- Экран детальной публикации с полным текстом, метаданными и навигацией назад.
- Понятные состояния загрузки, пустого списка и ошибок сети с кнопкой повтора.

## Дополнительно реализовано

- **Пагинация при скролле:** загрузка публикаций порциями по 10 штук (`_page`, `_limit` и определение конца списка по заголовку `X-Total-Count`). При ошибке догрузки следующей страницы текущий список сохраняется, а внизу появляется кнопка «Загрузить ещё».
- **Pull-to-Refresh:** обновление списка свайпом вниз. При сбое сети уже загруженные публикации не пропадают, а ошибка отображается в `Snackbar`.

## Запуск приложения

**Требования:** Android Studio, JDK 17, Android SDK 37 (`minSdk = 26`).

1. Клонируйте репозиторий и откройте проект в Android Studio.
2. Дождитесь завершения синхронизации Gradle.
3. Выберите эмулятор или физическое устройство и нажмите **Run** (`Shift + F10`).

Для сборки Debug APK через терминал выполните:

```bash
./gradlew assembleDebug
```

Готовый файл появится по пути `app/build/outputs/apk/debug/app-debug.apk`.