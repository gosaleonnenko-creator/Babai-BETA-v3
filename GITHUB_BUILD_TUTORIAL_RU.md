# Сборка «Бабайки» через GitHub Actions (Windows, без Java на компьютере)

Этот способ собирает мод в облаке GitHub. Локально устанавливать JDK 17 и Gradle не требуется. Нужен только аккаунт GitHub и приложение GitHub Desktop, чтобы загрузить папку проекта.

## 1. Скачай GitHub Desktop

Официальная страница: https://desktop.github.com/

Установи программу и войди через свой аккаунт GitHub (`Sign in to GitHub.com`).

## 2. Создай пустой локальный репозиторий

1. Открой GitHub Desktop.
2. Выбери `File` → `New repository...`.
3. В поле `Name` напиши `BabaykaMod`.
4. В `Local path` оставь, например, папку `Documents\GitHub`.
5. Поставь галочку `Initialize this repository with a README` можно оставить включённой.
6. Нажми `Create repository`.

GitHub Desktop создаст новую папку примерно здесь:

```text
C:\Users\ТВОЁ_ИМЯ\Documents\GitHub\BabaykaMod
```

## 3. Скопируй исходники мода в репозиторий

1. Открой исходную папку, распакованную из архива:

```text
C:\Users\gosal\Downloads\BabaykaMod_Forge_1.20.1_AUDITED\BabaykaMod
```

2. Выдели **всё содержимое внутри** папки `BabaykaMod` (включая скрытые файлы, если Проводник их показывает), скопируй.
3. Открой новую папку репозитория `Documents\GitHub\BabaykaMod`.
4. Вставь туда файлы. Согласись на объединение папок и замену README, если Windows спросит.
5. Проверь, что в корне новой папки лежат `build.gradle`, `settings.gradle`, `gradlew.bat`, `src` и `.github`.

Не копируй ZIP-архив внутрь репозитория. Папку `.gradle`, `build` и `run` добавлять не нужно — они исключены через `.gitignore`.

## 4. Опубликуй проект на GitHub

1. Вернись в GitHub Desktop. В левой панели появится список добавленных файлов.
2. Внизу слева в поле `Summary` напиши `Add Babayka mod source and GitHub build workflow`.
3. Нажми `Commit to main`.
4. В верхней панели нажми `Publish repository`.
5. Название оставь `BabaykaMod`.
6. Рекомендую оставить `Keep this code private` включённым, чтобы исходники не были публичными.
7. Нажми `Publish repository`.

## 5. Запусти облачную сборку

В репозитории на сайте GitHub:

1. Открой вкладку `Actions`.
2. Выбери workflow `Build Babayka Mod`.
3. После первой отправки файлов сборка должна запуститься автоматически. Если нет — нажми `Run workflow` → `Run workflow`.
4. Открой самый последний запуск.
5. Дождись зелёной галочки и надписи `success`.

Если увидишь красный крестик (`failure`), открой упавший шаг (`Build mod`) и скопируй последние 30–50 строк ошибки сюда. Не пытайся угадывать исправление.

## 6. Скачай готовый JAR

На странице успешного запуска прокрути вниз до раздела `Artifacts` и скачай:

```text
BabaykaMod-Forge-1.20.1
```

Распакуй скачанный ZIP. Внутри должен быть JAR мода, обычно:

```text
babayka-1.0.0.jar
```

## 7. Установи мод в Minecraft

1. Установи Minecraft Java 1.20.1 и Forge 47.2.0.
2. Скачай GeckoLib 4.8.6 именно для Forge 1.20.1.
3. Нажми `Win + R`, введи `%appdata%\.minecraft\mods` и нажми Enter.
4. Положи в `mods` оба файла: `babayka-1.0.0.jar` и JAR GeckoLib.
5. Запусти профиль Forge 1.20.1.

## Почему не нужен локальный Java 17

Workflow в `.github/workflows/build.yml` сам устанавливает Temurin JDK 17 и Gradle 8.1.1 на временный сервер GitHub Actions. Затем выполняет `gradle clean build --no-daemon` и сохраняет JAR в `Artifacts`.

В исходном архиве отсутствует `gradle/wrapper/gradle-wrapper.jar`, поэтому workflow намеренно не вызывает `gradlew.bat`: он устанавливает точный Gradle напрямую. Это также позволяет обойти прежнюю проблему, когда на компьютере была Java 8 и запуск производился не из папки проекта.

**Важно:** наличие workflow ещё не означает, что мод успешно собрался. Успех подтверждается только зелёной галочкой конкретного запуска GitHub Actions. Сам исходный проект ранее прошёл статические проверки, но реальная компиляция и тестирование Minecraft должны быть подтверждены этим запуском и последующим запуском игры.
