# Автотесты Books to Scrape и Wikipedia для Android

Итоговый проект по дисциплине «Тестирование сервисов и приложений».<br>
**Работу выполнил Ярцев Владислав.**

В [Books to Scrape](https://books.toscrape.com/) я проверил, можно ли найти книгу по жанру и совпадает ли цена в каталоге и в карточке. В [Wikipedia для Android](https://github.com/wikimedia/apps-android-wikipedia) меня интересовали первый запуск, поиск по части названия статьи и история запросов.

Оба набора я написал на Java с TestNG. В [контрольном запуске](docs/results.md) прошли все 12 проверок за 1 минуту 26 секунд.

| Что запустить | Команда из корня проекта | Проверок |
|---|---|---:|
| [Каталог в Chrome](#запуск-в-chrome) | `./gradlew test` | 6 |
| [Wikipedia на Android](#запуск-на-android) | `./gradlew mobileTest` | 6 |
| Оба набора по очереди | `./gradlew allUiTests` | 12 |

[План и критерии задания](TEST_PLAN.md) · [Сценарии](#сценарии-и-ожидаемые-результаты) · [Устройство проекта](#как-устроен-проект) · [Отчёты](#где-смотреть-результаты)

## Запуск в Chrome

Для сайта хватит JDK 21, Chrome и доступа в интернет. Укажите путь к JDK в `JAVA_HOME` и добавьте `$JAVA_HOME/bin` в `PATH`. Gradle Wrapper уже есть в репозитории.

```sh
git clone https://github.com/st0mb1e/autotesting.git
cd autotesting
java -version
./gradlew test
```

По умолчанию Chrome работает без окна. Если хотите увидеть, как тест открывает разделы *Travel* и *Mystery*, запустите его так.

```sh
./gradlew test --tests 'qa.tests.web.CatalogTest.menuFiltersByCategory' -Dweb.headless=false
```

При первом запуске Gradle скачает зависимости, а WebDriverManager подберёт ChromeDriver и сохранит его в `.gradle/webdrivers`. Команды в README рассчитаны на macOS и Linux. В Windows для запуска Gradle используйте `gradlew.bat`.

## Сценарии и ожидаемые результаты

### Книжный каталог

В каталоге вместо *A Light in the Attic* видно только *A Light in the ...*. Полное название я беру из атрибута `title` ссылки в [CatalogPage](src/test/java/qa/pages/web/CatalogPage.java).

- **W1. Главная страница.** Видны заголовок *All products*, счётчик *Page 1 of 50* и 20 разных книг.
- **W2. Выбор жанра.** Проверяю заголовок раздела и убеждаюсь, что в список не попала *A Light in the Attic* из раздела *Poetry*.
  - В *Travel* вижу 11 книг, среди них *It's Only the Himalayas*.
  - На первой странице *Mystery* вижу 20 книг, в том числе *Sharp Objects*.
- **W3. Перелистывание.** На второй странице 20 новых книг. После возврата порядок книг на первой странице сохраняется.
- **W4. Карточка книги.** Сверяю название *A Light in the Attic* и код UPC `a897fe39b1053632`. В каталоге и в карточке книга стоит £51.77. В наличии 22 экземпляра.
- **W5. Возврат к жанру.** Ссылка *Poetry* над карточкой ведёт в раздел, где есть эта же книга.

В [CatalogTest](src/test/java/qa/tests/web/CatalogTest.java) пять сценариев. Тест W2 запускается дважды через `@DataProvider`, поэтому в отчёте шесть проверок.

### Wikipedia

- **M1. Язык приложения.** При первом запуске открываю настройки языков. Первым в списке должен быть *English*.
- **M2. Открытие статьи.** Ввожу `Eiffel Tow`, выбираю *Eiffel Tower* и сверяю заголовок открытой статьи.
- **M3. Пустая выдача.** По запросу `Qzxvktrfpwlm982451653` появляется сообщение *No results*. Введённый текст остаётся в строке поиска.
- **M4. Повторный поиск.** Ввожу `Mount Ever`, очищаю строку и выбираю тот же запрос из истории. В строке снова вижу `Mount Ever`, в результатах — *Mount Everest*.
- **M5. Очистка истории.** Ищу `Saturn` и очищаю строку поиска. Запрос должен остаться в истории, пока я не подтвержу удаление.
- **M6. Главный экран.** Пропускаю персонализацию и проверяю порядок вкладок — *Home*, *Saved*, *Search*, *Activity*, *More*.

Слова *Eiffel Tower* встречаются и в заголовке, и в первом абзаце статьи. Если в M2 искать текст по всему экрану, тест может пройти даже при неверном заголовке. Поэтому в [ArticleScreen](src/test/java/qa/pages/mobile/ArticleScreen.java) я читаю заголовок прямо над кратким описанием статьи.

В M5 я дважды открываю одно и то же окно подтверждения.

```mermaid
flowchart LR
    A["В истории есть Saturn"] --> B{"Очистить историю?"}
    B -->|No| C["Saturn остался в списке"]
    C -->|Повторить удаление| B
    B -->|Yes| D["История пуста"]
```

## Запуск на Android

> [!WARNING]
> Для этих тестов нужен отдельный эмулятор или тестовое устройство без личного аккаунта. Перед каждым сценарием Appium очищает данные Wikipedia, включая историю и сохранённые списки. Само приложение остаётся на устройстве.

Я запускал тесты на эмуляторе Pixel 5 с Android 14 (API 34) и языком **English (US)**. Для поиска и открытия статей эмулятору нужен доступ к английской Wikipedia.

### Что установить

- JDK 21 с настроенной переменной `JAVA_HOME`.
- Node.js и npm. Я использовал Node.js 22.20.0 и npm 10.9.3.
- [Android SDK Command-line Tools](https://developer.android.com/studio#command-line-tools-only), Platform Tools, Build Tools и Android Emulator с аппаратным ускорением.

Укажите путь к SDK в `ANDROID_HOME`. На macOS это обычно `$HOME/Library/Android/sdk`, на Linux — `$HOME/Android/Sdk`. Если переменная не задана, [скрипт окружения](scripts/android-env.sh) ищет SDK в `.local/android-sdk` внутри проекта.

<details>
<summary>Как создать эмулятор Pixel 5 с Android 14</summary>

Выполните команды один раз из корня проекта. Для Apple Silicon оставьте `arm64-v8a`. Для Intel или AMD замените его на `x86_64`.

```sh
source scripts/android-env.sh
ABI=arm64-v8a
IMAGE="system-images;android-34;default;$ABI"
sdkmanager "platform-tools" "emulator" "build-tools;35.0.0" "platforms;android-34" "$IMAGE"
avdmanager create avd --name Wikipedia_API_34 --device pixel_5 --package "$IMAGE"
```

При установке ознакомьтесь с лицензией Android SDK. Если `avdmanager` предложит создать свой профиль оборудования, ответьте `no`.

</details>

### 1. Запустите эмулятор

Удобно открыть три вкладки терминала в папке проекта. В первой запустите эмулятор. Порт 5554 должен быть свободен.

```sh
source scripts/android-env.sh
emulator -avd Wikipedia_API_34 -port 5554 -no-snapshot -no-boot-anim -no-audio -no-window -gpu software
```

Чтобы видеть экран, уберите `-no-window`. Если тестовый эмулятор уже запущен, переходите к следующему шагу.

### 2. Установите Wikipedia и запустите Appium

Во второй вкладке проверьте, что Android загрузился.

```sh
source scripts/android-env.sh
adb devices
adb -s emulator-5554 shell getprop sys.boot_completed
```

Рядом с `emulator-5554` должен появиться статус `device`, а команда `getprop` должна вернуть `1`. Если у устройства другой номер, замените его во всех командах.

```sh
./scripts/install-wikipedia.sh emulator-5554
npm ci
npm run doctor
npm run appium
```

- [Скрипт установки](scripts/install-wikipedia.sh) скачивает [официальный APK Wikipedia 50626 от 16 декабря 2026 года](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk), сверяет SHA-256 и устанавливает приложение. Если ставите APK вручную, берите эту же версию. В других сборках могут отличаться экраны.
- `npm ci` устанавливает Appium Server 3.1.2 и UiAutomator2 6.7.7 в папку проекта. Версии зафиксированы в [package-lock.json](package-lock.json).
- В выводе `npm run doctor` ищите `0 required fixes needed`. Предупреждения о bundletool и GStreamer можно пропустить. Для этих тестов достаточно APK, трансляция экрана не нужна.

Оставьте Appium работать. При следующем запуске с тем же APK и зависимостями во второй вкладке достаточно выполнить `source scripts/android-env.sh` и `npm run appium`.

### 3. Запустите тесты

В третьей вкладке проверьте, что сервер отвечает и в ответе есть `"ready":true`.

```sh
curl -fsS http://127.0.0.1:4723/status
./gradlew mobileTest
```

| Что запустить | Команда |
|---|---|
| Только открытие статьи | `./gradlew mobileTest --tests 'qa.tests.mobile.SearchTest.searchOpensCorrectArticle'` |
| Все мобильные тесты на другом эмуляторе | `./gradlew mobileTest -Dmobile.udid=emulator-5556` |
| Увеличить время ожидания до 45 секунд | `./gradlew mobileTest -Dui.timeoutSeconds=45` |

После проверки остановите Appium сочетанием Ctrl+C. В этой же вкладке выполните `adb -s emulator-5554 emu kill`, чтобы выключить эмулятор.

## Как устроен проект

```mermaid
flowchart LR
    G["Gradle и TestNG"] -->|test| S["Selenium WebDriver"]
    S --> C["Chrome"] --> B["Books to Scrape"]
    G -->|mobileTest| A["Appium Server"]
    A --> U["UiAutomator2"] --> W["Wikipedia на Android"]
```

В [тестах](src/test/java/qa/tests) я оставил шаги сценариев и проверки. Поиск элементов, нажатия и ожидания вынес в классы [страниц сайта](src/test/java/qa/pages/web) и [экранов приложения](src/test/java/qa/pages/mobile) по шаблону Page Object. Каждый тест получает новую сессию. После теста [UiTest](src/test/java/qa/tests/UiTest.java) закрывает драйвер даже при ошибке.

[OnboardingTest](src/test/java/qa/tests/mobile/OnboardingTest.java) запускает приложение через `MainActivity`. Для [SearchTest](src/test/java/qa/tests/mobile/SearchTest.java) я открываю `SearchActivity` через системное действие Android `SEND` с типом `text/plain`. Так в каждом поисковом тесте можно сразу вводить запрос, не проходя заново экраны знакомства.

<details>
<summary>Версии инструментов и параметры запуска</summary>

Тесты я запускал на macOS 15.7.3 (Apple Silicon) с JDK 21.0.6, Gradle 8.14.3 и Chrome 159.0.8154.108. Версии библиотек указаны в [build.gradle](build.gradle), полное окружение — в [отчёте](docs/results.md).

Значения по умолчанию лежат в [config.properties](src/test/resources/config.properties). Параметр `-Dключ=значение` меняет настройку на один запуск.

| Параметр | За что отвечает |
|---|---|
| `web.url`, `web.headless` | Адрес каталога и запуск Chrome без окна |
| `mobile.server` | Адрес Appium, по умолчанию `http://127.0.0.1:4723` |
| `mobile.udid` | Номер устройства из `adb devices`, по умолчанию `emulator-5554` |
| `mobile.package` | Пакет приложения `org.wikipedia` |
| `mobile.mainActivity`, `mobile.searchActivity` | Экраны, с которых начинаются тесты |
| `ui.timeoutSeconds` | Сколько ждать появления элемента, по умолчанию 30 секунд |

</details>

## Где смотреть результаты

- **Chrome** — `build/reports/tests/test/index.html`.
- **Android** — `build/reports/tests/mobileTest/index.html`.
- **XML по каждому классу** — `build/test-results/test/` и `build/test-results/mobileTest/`.
- **При падении теста** — снимок экрана в `build/diagnostics/`. Для Android рядом сохраняется XML с деревом элементов.

Команда `./gradlew clean allUiTests` удаляет предыдущие отчёты и снимки, затем запускает оба набора заново.

Если Appium не создаёт сессию, проверьте `adb devices`, наличие приложения через `adb -s emulator-5554 shell pm path org.wikipedia` и адрес сервера.

Когда я отлаживал поиск, Wikipedia выдала *Cannot connect to internet*. В этом случае тест один раз нажимает *Retry*. Если связь не восстановилась, тест падает. Чтобы не спутать сбой сети с пустой выдачей, в M3 я отдельно проверяю сообщение *No results*.
