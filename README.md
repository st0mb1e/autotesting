# Автотесты Books to Scrape и Wikipedia для Android

Итоговый проект по дисциплине «Тестирование сервисов и приложений».<br>
**Работу выполнил Ярцев Владислав.**

В проекте было реализовано 11 сценариев на Java с использованием TestNG. Сценарий выбора жанра выполнялся дважды — для *Travel* и *Mystery*.

[Отчёт от 19 декабря 2026 года](docs/results.md) · [План проекта](TEST_PLAN.md) · [Подготовка](#подготовка-проекта) · [Запуск в Chrome](#запуск-в-chrome) · [Запуск на Android](#запуск-на-android)

| Объект тестирования | Окружение | Пройдено | Отчёты Gradle (XML) |
|---|---|---:|---|
| [Books to Scrape](https://books.toscrape.com/) | Chrome 159, macOS 15.7.3 | 6 из 6 | [CatalogTest](docs/reports/TEST-qa.tests.web.CatalogTest.xml) |
| [Wikipedia](https://github.com/wikimedia/apps-android-wikipedia) | Pixel 5, Android 14 (эмулятор) | 6 из 6 | [OnboardingTest](docs/reports/TEST-qa.tests.mobile.OnboardingTest.xml) · [SearchTest](docs/reports/TEST-qa.tests.mobile.SearchTest.xml) |

## Сценарии и ожидаемые результаты

### Книжный каталог

- **W1. Главная страница.** В каталоге отображаются 20 разных книг и счётчик *Page 1 of 50*.
- **W2. Выбор жанра.** В разделе *Travel* представлено 11 книг, на первой странице *Mystery* — 20. Заголовок соответствует выбранному жанру.
- **W3. Переход между страницами.** На второй странице нет книг с первой. При возврате сохраняется исходный порядок.
- **W4. Карточка книги.** Цена *A Light in the Attic* в каталоге и карточке совпадает (£51.77). В наличии 22 экземпляра.
- **W5. Возврат к жанру.** Ссылка *Poetry* в карточке открывает раздел с выбранной книгой.

### Wikipedia

- **M1. Язык приложения.** При первом запуске *English* стоит в начале списка языков.
- **M2. Открытие статьи.** По запросу `Eiffel Tow` в выдаче появляется *Eiffel Tower*. Заголовок открытой статьи совпадает с названием в выдаче.
- **M3. Пустая выдача.** При отсутствии совпадений появляется сообщение *No results*. Текст запроса сохраняется.
- **M4. Повторный поиск.** При выборе `Mount Ever` из истории восстанавливаются запрос и результат *Mount Everest*.
- **M5. Очистка истории.** После отмены удаления запрос `Saturn` остаётся в списке, после подтверждения история пуста.
- **M6. Главный экран.** После пропуска персонализации вкладки расположены в порядке *Home*, *Saved*, *Search*, *Activity*, *More*.

```mermaid
flowchart LR
    A["В истории есть Saturn"] --> B{"Очистить историю?"}
    B -->|No| C["Saturn остался в списке"]
    C -->|Повторить удаление| B
    B -->|Yes| D["История пуста"]
```

## Как устроен проект

В проекте использован шаблон Page Object. Действия и ожидания вынесены в классы [страниц сайта](src/test/java/qa/pages/web) и [экранов приложения](src/test/java/qa/pages/mobile). В [тестах](src/test/java/qa/tests) описаны сценарии и проверки.

```mermaid
flowchart LR
    G["Gradle и TestNG"] -->|test| S["Selenium WebDriver"]
    S --> C["Chrome"] --> B["Books to Scrape"]
    G -->|mobileTest| A["Appium Server"]
    A --> U["UiAutomator2"] --> W["Wikipedia на Android"]
```

## Подготовка проекта

Для обоих наборов нужны Git, JDK 21 (`JAVA_HOME`) и доступ в интернет. В проект включён Gradle Wrapper. TestNG, Selenium и Appium Java Client подключены в [build.gradle](build.gradle).

```sh
git clone https://github.com/st0mb1e/autotesting.git
cd autotesting
```

## Запуск в Chrome

Для веб-тестов требуется Google Chrome. Драйвер подбирается автоматически через WebDriverManager.

```sh
./gradlew test
```

По умолчанию Chrome запускается без окна. Команда для запуска с окном браузера — `./gradlew test -Dweb.headless=false`.

## Запуск на Android

> **Важно.** Перед каждым тестом Appium очищает данные Wikipedia. Для запуска нужен отдельный эмулятор без личного аккаунта.

- Для Appium использовались Node.js 22.20.0 и npm 10.9.3.
- В [Android SDK](https://developer.android.com/studio#command-line-tools-only) нужны Command-line Tools, Platform Tools, Build Tools и Android Emulator. Путь к SDK задаётся в `ANDROID_HOME`.
- Для установки APK нужны Bash, curl 7.71 или новее и `shasum` либо `sha256sum`.
- Язык эмулятора — English (US). Для поиска статей нужен доступ к английской Wikipedia.

<details>
<summary>Создание эмулятора Pixel 5 с Android 14</summary>

Для Apple Silicon используется `ABI=arm64-v8a`, для Intel и AMD — `ABI=x86_64`.

```sh
source scripts/android-env.sh
ABI=arm64-v8a
IMAGE="system-images;android-34;default;$ABI"
sdkmanager "platform-tools" "emulator" "build-tools;35.0.0" "platforms;android-34" "$IMAGE"
avdmanager create avd --name Wikipedia_API_34 --device pixel_5 --package "$IMAGE"
```

</details>

Команды выполняются из корня проекта в трёх вкладках терминала.

**1. Запуск эмулятора**

```sh
source scripts/android-env.sh
emulator -avd Wikipedia_API_34 -port 5554 -no-snapshot -no-boot-anim -no-audio -no-window -gpu software
```

**2. Установка Wikipedia и запуск Appium**

После сообщения `Boot completed` в первой вкладке можно запустить [установку Wikipedia 50626](scripts/install-wikipedia.sh) из [официального APK](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk). Команда `npm ci` устанавливает Appium 3.1.2 и UiAutomator2 6.7.7.

```sh
source scripts/android-env.sh
./scripts/install-wikipedia.sh emulator-5554
npm ci
npm run appium
```

**3. Запуск мобильных тестов**

```sh
./gradlew mobileTest
```

Номер эмулятора задаётся при установке APK и при запуске тестов (`-Dmobile.udid=emulator-5554`). Остальные параметры приведены в [config.properties](src/test/resources/config.properties).

## Общий запуск и отчёты

После запуска эмулятора и Appium команда `./gradlew clean allUiTests` выполняет оба набора тестов. Отчёты Gradle сохраняются в формате HTML.

- **Chrome** — `build/reports/tests/test/index.html`
- **Android** — `build/reports/tests/mobileTest/index.html`
