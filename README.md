# UI-тесты Books to Scrape и Wikipedia для Android

Проект проверяет [каталог Books to Scrape](https://books.toscrape.com/) в Chrome и поиск, историю запросов и языковые настройки в [Wikipedia для Android](https://github.com/wikimedia/apps-android-wikipedia). Оба набора используют Java, TestNG и Gradle Wrapper. Веб-тесты запускаются отдельно от Appium.

[План и критерии](TEST_PLAN.md) · [Пример отчёта](docs/results.md) · [Настройки](src/test/resources/config.properties)

Проверено на macOS 15.7.3 (Apple Silicon) с JDK 21.0.6 и Gradle 8.14.3. Веб-набор запускался в Chrome 159.0.8154.108. Мобильный набор запускался на эмуляторе Pixel 5 с Android 14/API 34, локалью en-US и Wikipedia 50626. Драйвер UiAutomator2 6.7.7 работает через Appium Server 3.1.2.

| Набор | Команда из корня проекта | Что требуется |
|---|---|---|
| Веб | `./gradlew test` | JDK 21, Chrome, доступ к интернету |
| Android | `./gradlew mobileTest` | JDK 21, тестовый эмулятор с Wikipedia, локальный Appium |
| Оба подряд | `./gradlew allUiTests` | Оба окружения |

## Быстрый запуск в Chrome

Установите JDK 21 и Google Chrome, задайте `JAVA_HOME` и добавьте `$JAVA_HOME/bin` в `PATH`. Отдельная установка Gradle не нужна. Команды ниже рассчитаны на macOS и Linux. В Windows команды Gradle запускаются через `gradlew.bat`.

```sh
git clone https://github.com/st0mb1e/autotesting.git
cd autotesting
java -version
./gradlew test
```

WebDriverManager подбирает ChromeDriver для установленного Chrome и сохраняет его в `.gradle/webdrivers`. При первом запуске нужны доступ к Maven Central, сервисам Gradle и Chrome for Testing. По умолчанию Chrome работает без окна. Для запуска с окном или выбора одного метода используйте следующие команды.

```sh
./gradlew test -Dweb.headless=false
./gradlew test --tests 'qa.tests.web.CatalogTest.menuFiltersByCategory'
```

## Запуск Wikipedia на Android

Используйте отдельное тестовое устройство с английским интерфейсом (English US), доступом к английской Wikipedia и без личного аккаунта. **Перед каждым мобильным тестом Appium очищает данные приложения Wikipedia**, в том числе локальные списки и историю. APK остаётся установленным.

### 1. Подготовка SDK и эмулятора

Нужны [Android SDK Command-line Tools](https://developer.android.com/studio#command-line-tools-only), Platform Tools, Build Tools и Android Emulator с аппаратным ускорением. Для Appium нужны Node.js 22.20.0 и npm 10.9.3 либо совместимые версии. Укажите в `ANDROID_HOME` каталог SDK. Для SDK из Android Studio на macOS это обычно `$HOME/Library/Android/sdk`, на Linux — `$HOME/Android/Sdk`.

Выполняйте команды из корня проекта. В каждом новом терминале для Android подключайте `source scripts/android-env.sh`. Скрипт добавляет инструменты в `PATH`. Если `ANDROID_HOME` не задан и в проекте есть SDK в `.local/android-sdk`, скрипт выберет его.

Следующие команды нужны только при создании эмулятора. Для Mac с Apple Silicon используйте `arm64-v8a`, для компьютера с Intel или AMD укажите `x86_64`. При установке ознакомьтесь с лицензией Android SDK.

```sh
source scripts/android-env.sh
ABI=arm64-v8a
IMAGE="system-images;android-34;default;$ABI"
sdkmanager "platform-tools" "emulator" "build-tools;35.0.0" "platforms;android-34" "$IMAGE"
avdmanager create avd --name Wikipedia_API_34 --device pixel_5 --package "$IMAGE"
```

Если `avdmanager` предложит создать собственный профиль оборудования, выберите `no`. Убедитесь, что порт 5554 свободен. Запустите эмулятор в первом терминале и оставьте его работать.

```sh
source scripts/android-env.sh
emulator -avd Wikipedia_API_34 -port 5554 -no-snapshot -no-boot-anim -no-audio -no-window -gpu software
```

Для наблюдения за интерфейсом уберите `-no-window`. При использовании уже созданного тестового эмулятора достаточно запустить его и узнать идентификатор через `adb devices`.

### 2. Установка приложения и старт Appium

Во втором терминале проверьте готовность системы. Устройство должно иметь статус `device`, а свойство `sys.boot_completed` должно вернуть `1`.

```sh
source scripts/android-env.sh
adb devices
adb -s emulator-5554 shell getprop sys.boot_completed
./scripts/install-wikipedia.sh emulator-5554
npm ci
npm run doctor
npm run appium
```

Скрипт загружает [официальный APK Wikipedia 50626 от 16.12.2026](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk), проверяет SHA-256 и устанавливает его через `adb install -r`. При ручной установке используйте этот же APK. Обновления Wikipedia могут менять разметку экранов.

Команда `npm ci` ставит Appium Server и драйвер UiAutomator2 локально по [package-lock.json](package-lock.json). Отдельно ставить глобальный Appium или регистрировать драйвер не нужно. Убедитесь, что `doctor` показывает `0 required fixes needed`. Предупреждения об отсутствии bundletool и GStreamer допустимы для тестирования установленного APK без трансляции экрана. Оставьте второй терминал с сервером открытым.

### 3. Выполнение тестов

В третьем терминале проверьте готовность Appium. В ответе на запрос `/status` ожидается `"ready":true`. Затем выберите нужную команду Gradle.

```sh
curl -fsS http://127.0.0.1:4723/status
./gradlew mobileTest
```

Для другого тестового эмулятора замените серийный номер и в команде установки APK, и в команде запуска. Параметр `--tests` позволяет выбрать отдельный класс или метод.

```sh
./gradlew mobileTest -Dmobile.udid=emulator-5556
./gradlew mobileTest --tests 'qa.tests.mobile.SearchTest.searchOpensCorrectArticle'
./gradlew clean allUiTests
```

Чтобы закончить работу, остановите Appium сочетанием Ctrl+C и выполните `adb -s emulator-5554 emu kill` в терминале с настроенным SDK.

## Сценарии и ожидаемые результаты

| ID | Действия | Проверка |
|---|---|---|
| W1 | Открыть главную страницу каталога | Заголовок All products, страница 1 из 50, 20 разных книг |
| W2 | Выбрать Travel и Mystery по очереди через DataProvider | У каждой категории свой заголовок, число карточек и ожидаемая книга. Книга из Poetry отсутствует |
| W3 | Перейти на следующую страницу и вернуться | Выдача второй страницы отличается, исходный порядок восстанавливается |
| W4 | Открыть A Light in the Attic | Заголовок, UPC, цена £51.77 и наличие 22 экземпляров. Цена совпадает с каталогом |
| W5 | Из карточки перейти по ссылке Poetry | Открывается категория, содержащая выбранную книгу |
| M1 | Пройти первые экраны знакомства и открыть языковые настройки | В списке первым указан English |
| M2 | Ввести Eiffel Tow, выбрать Eiffel Tower | В открытой статье виден полный заголовок Eiffel Tower |
| M3 | Ввести заведомо отсутствующий запрос | Отображается явное сообщение об отсутствии результатов, строка запроса сохраняется |
| M4 | Очистить строку Mount Ever и выбрать запрос из недавних | Восстанавливаются запрос и результат Mount Everest |
| M5 | Запросить очистку истории, сначала отменить, затем подтвердить | Отмена сохраняет Saturn, подтверждение возвращает пустую историю |
| M6 | Завершить знакомство с приложением и пропустить персонализацию | На главном экране видны Home, Saved, Search, Activity и More в этом порядке |

## Архитектура и параметры

[Сборка](build.gradle) фиксирует версии Selenium, WebDriverManager, TestNG и Appium Java Client. [Веб-страницы](src/test/java/qa/pages/web) и [экраны Android](src/test/java/qa/pages/mobile) содержат локаторы, действия и явные ожидания. [Тесты](src/test/java/qa/tests) задают сценарии и проверяют результат. Каждый метод работает в новой сессии. После завершения `@AfterMethod(alwaysRun = true)` закрывает драйвер.

Для проверки первого запуска используется MainActivity. Поисковые тесты открывают SearchActivity через поддерживаемое приложением действие Android SEND для `text/plain`. Они вводят запрос через интерфейс и не зависят от содержимого персональной ленты.

Значение `-Dключ=значение` имеет приоритет над [config.properties](src/test/resources/config.properties).

| Параметр | Назначение |
|---|---|
| `web.url`, `web.headless` | Адрес каталога и запуск Chrome без окна |
| `mobile.server` | Базовый адрес Appium, по умолчанию `http://127.0.0.1:4723` |
| `mobile.udid` | Серийный номер выделенного устройства, по умолчанию `emulator-5554` |
| `mobile.package` | Установленный пакет `org.wikipedia` |
| `mobile.mainActivity`, `mobile.searchActivity` | Точки входа для первого запуска и поиска |
| `ui.timeoutSeconds` | Максимальное время одного явного ожидания, по умолчанию 30 секунд |

## Диагностика и отчёты

- После запуска откройте `build/reports/tests/test/index.html` для сайта или `build/reports/tests/mobileTest/index.html` для Android. XML находится в `build/test-results/<задача>/`. [Пример прогона](docs/results.md) содержит результаты по каждому тесту.
- При ошибке внутри теста в `build/diagnostics/` сохраняется снимок экрана, для Android также сохраняется XML интерфейса. `clean` удаляет все локальные отчёты и снимки.
- Если не создаётся мобильная сессия, проверьте `adb devices`, `adb -s emulator-5554 shell pm path org.wikipedia`, адрес сервера и `npm run doctor`. Запускайте Appium из каталога проекта.
- Если Wikipedia сообщает об ошибке подключения при поиске или загрузке статьи, тест один раз нажимает Retry в приложении. Повторная ошибка соединения или отсутствие ожидаемого текста приводят к падению теста. Проверьте сеть внутри эмулятора, язык и версию APK. При медленном соединении можно увеличить предел ожидания, например `./gradlew mobileTest -Dui.timeoutSeconds=45`.
