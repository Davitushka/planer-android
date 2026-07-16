# Планер

Приложение для управления задачами и заметками: категории, дедлайны, поиск, локальное хранение.

## Скачать APK

Релизы: https://github.com/Davitushka/planer-android/releases

Или собери сам: `.\gradlew.bat assembleDebug` -> `app/build/outputs/apk/debug/app-debug.apk`

На телефоне разреши установку из этого источника и открой APK.

## Технологии

- **RecyclerView**: списки с `DiffUtil`
- **ViewPager2**: свайп между разделами
- **Room**: локальная БД (SQLite)
- **SharedPreferences**: настройки

## Возможности

- Задачи: CRUD, категории, дедлайны, отметка выполнения
- Заметки: CRUD
- Поиск в тулбаре (по текущему разделу)
- Свайп между Задачами и Заметками
- Настройки: выполненные, сортировка, тёмная тема

## Как запустить

1. Открой папку проекта в **Android Studio** -> Run
2. Или:
```bash
cd TodoList
.\gradlew.bat installDebug
```

## Структура

```
app/src/main/java/com/exam/todolist/
  data/     Task, Note, Room, repositories
  ui/       MainActivity, adapters, editors
  util/     Prefs, TaskFormat
```

## Требования

- minSdk 24, targetSdk 35
- Kotlin, View Binding, Material 3
