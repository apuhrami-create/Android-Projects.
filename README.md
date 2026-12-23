# Android Projects

Единое хранилище Android-проектов на Kotlin.

## Структура

Каждое приложение размещается в отдельной папке внутри `projects/`:

```text
projects/
  Astra/
    app/
    gradle/
    gradlew
    settings.gradle.kts
    build.gradle.kts
  Currency-World/
    app/
    gradle/
    gradlew
    settings.gradle.kts
    build.gradle.kts
  Nexus-Control-AI/
    ...
.github/
  workflows/
    android-ci.yml
```

Названия папок проектов — латиницей, без пробелов. Каждый проект должен содержать собственный Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`).

## Автоматическая проверка и сборка

GitHub Actions запускает тесты и Debug-сборку при изменениях в `projects/**`, а также вручную через вкладку **Actions**.

APK публикуются как артефакты запуска workflow. Это Debug APK для проверки, не подписанный релиз.

## Правила безопасности

- Не добавляйте в Git пароли, API-ключи, токены, keystore и файлы с приватными данными.
- Секреты для CI храните в **Settings → Secrets and variables → Actions**.
- Не отключайте проверку TLS/HTTPS ради обхода ошибок сертификатов.
- Перед добавлением стороннего кода проверяйте его источник и лицензию.

## Текущие проекты

Список приложений и их статус ведётся в [projects/README.md](projects/README.md).
