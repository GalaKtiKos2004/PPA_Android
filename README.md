# JsonPosts

`JSONP-POSTS-MOD_D16_THROTTLE_500MS`

Android-приложение для просмотра постов через [JSONPlaceholder API](https://jsonplaceholder.typicode.com/).

## Endpoints

| Действие | Endpoint |
|---|---|
| Список постов | `GET /posts` |
| Фильтр по userId | `GET /posts?userId=<id>` |
| Пост по id | `GET /posts/{id}` |

## Модификатор MOD_D16_THROTTLE_500MS

Реализован `RequestThrottler` (`util/RequestThrottler.kt`) — не даёт отправить больше 1 запроса в 500ms.

Throttle применяется к **обоим** действиям:
- **Кнопка Refresh** в toolbar
- **Кнопка Search** (фильтрация по User ID)

При попытке нажать раньше чем через 500ms — появляется Snackbar с оставшимся временем ожидания. Реализация потокобезопасна (`AtomicLong` + `compareAndSet`, монотонные часы через `SystemClock.elapsedRealtime()`).

## Стек

Kotlin · Jetpack Compose · Material3 · Coroutines/StateFlow · Retrofit/OkHttp · Hilt · Navigation Compose

## Слои

```
data/remote/         — Retrofit-интерфейс, DTO
data/repository/     — маппинг DTO → domain, обёртка ошибок
domain/model/        — Post, PostDetail
domain/repository/   — интерфейс PostRepository
di/                  — NetworkModule (@Provides) + RepositoryModule (@Binds)
util/                — RequestThrottler
ui/posts/            — список постов + ViewModel с throttle
ui/postdetail/       — экран деталей + ViewModel
ui/components/       — LoadingContent, ErrorContent
ui/navigation/       — AppNavigation
```

## Состояния UI

Loading → Success / Failure + кнопка Retry

## Скриншоты

В папке Screenshots

## Запуск

Android Studio → Sync → Run (minSdk 26)
