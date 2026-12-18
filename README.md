# Автотесты Books to Scrape и Wikipedia для Android

Итоговый проект по дисциплине «Тестирование сервисов и приложений».<br>
**Работу выполнил Ярцев Владислав.**

В проекте было реализовано 11 сценариев автоматизированного тестирования на Java с использованием TestNG.

- В книжном каталоге [Books to Scrape](https://books.toscrape.com/) с помощью Selenium проверены выбор жанра, переходы между страницами, цена и наличие книги.
- В приложении [Wikipedia для Android](https://github.com/wikimedia/apps-android-wikipedia) с помощью Appium проверены первый запуск, поиск статей и работа с историей запросов.

Сценарий выбора жанра был выполнен для двух категорий. В результате [контрольного запуска](docs/results.md) пройдены все 12 проверок. Общее время выполнения составило 1 минуту 26 секунд.

| Набор тестов | Команда из корня проекта | Проверок |
|---|---|---:|
| [Каталог в Chrome](#запуск-в-chrome) | `./gradlew test` | 6 |
| [Wikipedia на Android](#запуск-на-android) | `./gradlew mobileTest` | 6 |
| Оба набора по очереди | `./gradlew allUiTests` | 12 |

[План и критерии задания](TEST_PLAN.md) · [Сценарии](#сценарии-и-ожидаемые-результаты) · [Устройство проекта](#как-устроен-проект) · [Отчёты](#где-смотреть-результаты)

## Запуск в Chrome

Для запуска веб-тестов требуются JDK 21, Google Chrome и доступ в интернет. Путь к JDK указывается в `JAVA_HOME`, а `$JAVA_HOME/bin` добавляется в `PATH`. Gradle Wrapper включён в репозиторий.

```sh
git clone https://github.com/st0mb1e/autotesting.git
cd autotesting
java -version
./gradlew test
```

По умолчанию Chrome запускается без окна. С параметром `-Dweb.headless=false` переходы по разделам *Travel* и *Mystery* видны в окне браузера.

```sh
./gradlew test --tests 'qa.tests.web.CatalogTest.menuFiltersByCategory' -Dweb.headless=false
```

При первом запуске Gradle загружает зависимости, а WebDriverManager подбирает ChromeDriver и сохраняет его в `.gradle/webdrivers`. Команды приведены для macOS и Linux. В Windows для запуска Gradle используется `gradlew.bat`.

## Сценарии и ожидаемые результаты

### Книжный каталог

В каталоге название книги отображается в сокращённом виде — «A Light in the ...». Для проверки полного названия *A Light in the Attic* в классе [CatalogPage](src/test/java/qa/pages/web/CatalogPage.java) используется атрибут `title` ссылки.

- **W1. Главная страница.** На странице отображаются заголовок *All products*, счётчик *Page 1 of 50* и 20 разных книг.
- **W2. Выбор жанра.** Заголовок соответствует выбранному разделу. Книга *A Light in the Attic* из раздела *Poetry* отсутствует в обеих подборках.
  - В разделе *Travel* представлено 11 книг, среди них *It's Only the Himalayas*.
  - На первой странице раздела *Mystery* представлено 20 книг, в том числе *Sharp Objects*.
- **W3. Переход между страницами.** На второй странице отображаются 20 книг, которых не было на первой. При возврате сохраняется исходный порядок книг.
- **W4. Карточка книги.** В карточке *A Light in the Attic* указан код UPC `a897fe39b1053632`. В наличии 22 экземпляра. Цена в каталоге и карточке совпадает и составляет £51.77.
- **W5. Возврат к жанру.** Ссылка *Poetry* над карточкой ведёт в раздел, где есть эта же книга.

В классе [CatalogTest](src/test/java/qa/tests/web/CatalogTest.java) реализовано пять сценариев. Для W2 данные по категориям *Travel* и *Mystery* передаются через `@DataProvider`.

### Wikipedia

- **M1. Язык приложения.** При первом запуске *English* занимает верхнюю строку в списке языков.
- **M2. Открытие статьи.** По запросу `Eiffel Tow` в результатах появляется *Eiffel Tower*. При выборе результата открывается статья с заголовком *Eiffel Tower*.
- **M3. Пустая выдача.** По запросу `Qzxvktrfpwlm982451653` появляется сообщение *No results*. Введённый текст остаётся в строке поиска.
- **M4. Повторный поиск.** После очистки строки запрос `Mount Ever` доступен в истории. При его выборе текст запроса восстанавливается, а в результатах снова появляется *Mount Everest*.
- **M5. Очистка истории.** При отмене удаления запрос `Saturn` остаётся в истории. После подтверждения удаления список пуст.
- **M6. Главный экран.** После пропуска персонализации вкладки отображаются в порядке *Home*, *Saved*, *Search*, *Activity*, *More*.

Слова *Eiffel Tower* встречаются и в заголовке, и в первом абзаце статьи. Чтобы исключить ложное совпадение в M2, в классе [ArticleScreen](src/test/java/qa/pages/mobile/ArticleScreen.java) проверяется только заголовок над кратким описанием статьи.

В сценарии M5 были проверены оба варианта ответа в окне подтверждения.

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

Мобильные тесты были выполнены на эмуляторе Pixel 5 с Android 14 (API 34) и языком интерфейса **English (US)**. Для поиска и открытия статей требуется доступ к англоязычному разделу Wikipedia.

### Требования к окружению

- JDK 21 с настроенной переменной `JAVA_HOME`.
- Node.js и npm. При контрольном запуске использовались Node.js 22.20.0 и npm 10.9.3.
- [Android SDK Command-line Tools](https://developer.android.com/studio#command-line-tools-only), Platform Tools, Build Tools и Android Emulator с аппаратным ускорением.

Путь к SDK задаётся в `ANDROID_HOME`. На macOS это обычно `$HOME/Library/Android/sdk`, на Linux — `$HOME/Android/Sdk`. Если переменная не задана, [скрипт окружения](scripts/android-env.sh) ищет SDK в `.local/android-sdk` внутри проекта.

<details>
<summary>Создание эмулятора Pixel 5 с Android 14</summary>

Команды выполняются один раз из корня проекта. Для Apple Silicon переменной `ABI` присваивается значение `arm64-v8a`, для Intel и AMD — `x86_64`.

```sh
source scripts/android-env.sh
ABI=arm64-v8a
IMAGE="system-images;android-34;default;$ABI"
sdkmanager "platform-tools" "emulator" "build-tools;35.0.0" "platforms;android-34" "$IMAGE"
avdmanager create avd --name Wikipedia_API_34 --device pixel_5 --package "$IMAGE"
```

При установке необходимо ознакомиться с лицензией Android SDK. Если `avdmanager` предлагает создать собственный профиль оборудования, для стандартного профиля Pixel 5 выбирается `no`.

</details>

### 1. Запуск эмулятора

Для эмулятора, сервера Appium и тестов используются три вкладки терминала. В каждой из них команды выполняются из корня проекта. В первой вкладке запускается эмулятор на свободном порту 5554.

```sh
source scripts/android-env.sh
emulator -avd Wikipedia_API_34 -port 5554 -no-snapshot -no-boot-anim -no-audio -no-window -gpu software
```

Для запуска с графическим интерфейсом из команды исключается параметр `-no-window`. Если тестовый эмулятор уже запущен, этот шаг можно пропустить.

### 2. Установка Wikipedia и запуск Appium

Во второй вкладке проверяется готовность Android к работе.

```sh
source scripts/android-env.sh
adb devices
adb -s emulator-5554 shell getprop sys.boot_completed
```

После загрузки Android в выводе `adb devices` у `emulator-5554` появляется статус `device`, а команда `getprop` возвращает `1`. Для другого устройства во всех командах указывается его серийный номер.

```sh
./scripts/install-wikipedia.sh emulator-5554
npm ci
npm run doctor
npm run appium
```

- [Скрипт установки](scripts/install-wikipedia.sh) загружает [официальный APK Wikipedia 50626 от 16 декабря 2026 года](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk), проверяет SHA-256 и устанавливает приложение. Для ручной установки используется та же версия APK, поскольку в других сборках может отличаться разметка экранов.
- `npm ci` устанавливает Appium Server 3.1.2 и UiAutomator2 6.7.7 в папку проекта. Версии зафиксированы в [package-lock.json](package-lock.json).
- При успешной проверке окружения `npm run doctor` выводит `0 required fixes needed`. Предупреждения об отсутствии bundletool и GStreamer допустимы при работе с установленным APK без трансляции экрана.

Во время тестирования сервер Appium должен оставаться запущенным. Если APK и зависимости уже установлены, при следующем запуске во второй вкладке достаточно выполнить `source scripts/android-env.sh` и `npm run appium`.

### 3. Выполнение тестов

В третьей вкладке проверяется состояние Appium. После получения ответа с `"ready":true` запускаются мобильные тесты.

```sh
curl -fsS http://127.0.0.1:4723/status
./gradlew mobileTest
```

| Вариант запуска | Команда |
|---|---|
| Открытие статьи | `./gradlew mobileTest --tests 'qa.tests.mobile.SearchTest.searchOpensCorrectArticle'` |
| Все мобильные тесты на другом эмуляторе | `./gradlew mobileTest -Dmobile.udid=emulator-5556` |
| Ожидание до 45 секунд | `./gradlew mobileTest -Dui.timeoutSeconds=45` |

После завершения тестов сервер Appium останавливается во второй вкладке сочетанием клавиш Ctrl+C. В этой же вкладке эмулятор выключается командой `adb -s emulator-5554 emu kill`.

## Как устроен проект

```mermaid
flowchart LR
    G["Gradle и TestNG"] -->|test| S["Selenium WebDriver"]
    S --> C["Chrome"] --> B["Books to Scrape"]
    G -->|mobileTest| A["Appium Server"]
    A --> U["UiAutomator2"] --> W["Wikipedia на Android"]
```

В обоих наборах тестов был применён шаблон Page Object. Поиск элементов, действия и явные ожидания вынесены в классы [страниц сайта](src/test/java/qa/pages/web) и [экранов приложения](src/test/java/qa/pages/mobile). В [тестах](src/test/java/qa/tests) описаны шаги сценариев и проверки результатов.

Для каждого теста создаётся отдельная сессия. После завершения теста класс [UiTest](src/test/java/qa/tests/UiTest.java) закрывает драйвер даже в случае ошибки.

Для проверки первого запуска в [OnboardingTest](src/test/java/qa/tests/mobile/OnboardingTest.java) используется `MainActivity`. В [SearchTest](src/test/java/qa/tests/mobile/SearchTest.java) реализован прямой переход к `SearchActivity` через системное действие Android `SEND` с типом `text/plain`. Это позволяет выполнять поиск без повторного прохождения вводных экранов.

<details>
<summary>Версии инструментов и параметры запуска</summary>

Контрольный запуск был выполнен на macOS 15.7.3 (Apple Silicon) с JDK 21.0.6, Gradle 8.14.3 и Chrome 159.0.8154.108. Версии библиотек указаны в [build.gradle](build.gradle), полная конфигурация — в [отчёте](docs/results.md).

Значения по умолчанию заданы в [config.properties](src/test/resources/config.properties). Параметр `-Dключ=значение` изменяет настройку на один запуск.

| Параметр | Назначение |
|---|---|
| `web.url`, `web.headless` | Адрес каталога и запуск Chrome без окна |
| `mobile.server` | Адрес Appium, по умолчанию `http://127.0.0.1:4723` |
| `mobile.udid` | Номер устройства из `adb devices`, по умолчанию `emulator-5554` |
| `mobile.package` | Пакет приложения `org.wikipedia` |
| `mobile.mainActivity`, `mobile.searchActivity` | Экраны, с которых начинаются тесты |
| `ui.timeoutSeconds` | Предельное время ожидания элемента, по умолчанию 30 секунд |

</details>

## Где смотреть результаты

- **Chrome** — `build/reports/tests/test/index.html`.
- **Android** — `build/reports/tests/mobileTest/index.html`.
- **XML по каждому классу** — `build/test-results/test/` и `build/test-results/mobileTest/`.
- **При ошибке в тесте** в `build/diagnostics/` сохраняется снимок экрана. Для Android дополнительно сохраняется XML с деревом элементов.

Команда `./gradlew clean allUiTests` удаляет предыдущие отчёты и снимки, затем запускает оба набора заново.

Если Appium не создаёт сессию, следует проверить адрес сервера, список устройств (`adb devices`) и наличие приложения на эмуляторе (`adb -s emulator-5554 shell pm path org.wikipedia`).

При отладке поиска была зафиксирована ошибка *Cannot connect to internet*. На случай сбоя связи предусмотрена одна повторная попытка через кнопку *Retry*. Если соединение не восстановлено, тест завершается с ошибкой. В сценарии M3 отсутствие результатов подтверждается сообщением *No results*.
