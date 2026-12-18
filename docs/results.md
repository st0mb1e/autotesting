# Результаты контрольного запуска

19 декабря 2026 года (МСК) тесты были запущены из чистой копии репозитория. Сначала каждый набор проверялся отдельно, затем оба набора были выполнены последовательно. Ошибок и пропусков не было.

| Команда | Пройдено | Время сборки |
|---|---:|---:|
| `./gradlew test` | 6 из 6 | 31 с |
| `./gradlew mobileTest` | 6 из 6 | 1 мин 5 с |
| `./gradlew clean allUiTests` | 12 из 12 | 1 мин 32 с |

## Окружение

| Компонент | Проверенная конфигурация |
|---|---|
| Сборка | macOS 15.7.3 arm64, Temurin 21.0.6, Gradle 8.14.3, TestNG 7.11.0 |
| Веб | Selenium 4.49.0, WebDriverManager 6.4.1, Chrome 159.0.8154.108 без окна, ChromeDriver 159.0.8154.112 |
| Android | Эмулятор 37.3.10, Pixel 5, Android 14 (API 34), ARM64, 1080 × 2340, en-US |
| Wikipedia | org.wikipedia, 50626-r-2026-12-16, установка официального APK до начала тестов |
| Appium | Java Client 10.1.1, Server 3.1.2, UiAutomator2 6.7.7, Node.js 22.20.0, npm 10.9.3 |

## Результаты общего запуска

Сценарий W2 выполнен для двух категорий. Время отдельных проверок взято из XML Gradle. В общее время сборки также входят подготовка и завершение сессий.

| ID | Проверка | Метод TestNG | Время, с | Результат |
|---|---|---|---:|---|
| W1 | Первая страница каталога | firstPageShowsTwentyDistinctBooks | 0.150 | Пройдена |
| W2 | Категория Travel | menuFiltersByCategory[0] | 0.714 | Пройдена |
| W2 | Категория Mystery | menuFiltersByCategory[1] | 2.156 | Пройдена |
| W3 | Переход между страницами | pagingForwardAndBackRestoresTheOriginalList | 1.515 | Пройдена |
| W4 | Цена, код и наличие книги | bookDetailsMatchCatalogAndShowStock | 0.582 | Пройдена |
| W5 | Переход из карточки в Poetry | breadcrumbReturnsToTheBooksOwnCategory | 1.370 | Пройдена |
| M1 | Язык при первом запуске | firstLaunchOpensLanguageSettingsWithEnglishAsPrimary | 4.022 | Пройдена |
| M2 | Заголовок открытой статьи Eiffel Tower | searchOpensCorrectArticle | 7.692 | Пройдена |
| M3 | Сообщение о пустой выдаче | unmatchedQueryShowsAnExplicitEmptyState | 3.459 | Пройдена |
| M4 | Повтор недавнего запроса | recentSearchRestoresQueryAndResults | 5.242 | Пройдена |
| M5 | Отмена и подтверждение очистки | historyIsOnlyClearedAfterConfirmation | 7.361 | Пройдена |
| M6 | Навигация после пропуска персонализации | skipPersonalizationOpensMainNavigation | 6.755 | Пройдена |

## Выгрузки Gradle

[CatalogTest.xml](reports/TEST-qa.tests.web.CatalogTest.xml) · [OnboardingTest.xml](reports/TEST-qa.tests.mobile.OnboardingTest.xml) · [SearchTest.xml](reports/TEST-qa.tests.mobile.SearchTest.xml)

Из XML исключены имя компьютера и потоки вывода, в которых могут встречаться локальные пути. Названия проверок, время, счётчики и результаты сохранены.

[Сценарии и команды запуска](../README.md) · [Критерии готовности](../TEST_PLAN.md)
