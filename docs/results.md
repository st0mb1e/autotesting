# Результаты контрольного запуска

18 декабря 2026 года выполнена команда `./gradlew clean allUiTests`. Сборка заняла 1 мин 26 с. Прошли все 12 проверок без ошибок и пропусков. Для веб-набора это пять сценариев с двумя вариантами проверки категории. Для Android — шесть отдельных сценариев.

## Окружение

| Компонент | Проверенная конфигурация |
|---|---|
| Сборка | macOS 15.7.3 arm64, Temurin 21.0.6, Gradle 8.14.3, TestNG 7.11.0 |
| Веб | Selenium 4.49.0, WebDriverManager 6.4.1, Chrome 159.0.8154.108 без окна, ChromeDriver 159.0.8154.112 |
| Android | Эмулятор 37.3.10, Pixel 5, Android 14 (API 34), ARM64, 1080 × 2340, en-US |
| Wikipedia | org.wikipedia, 50626-r-2026-12-16, установка официального APK до начала тестов |
| Appium | Java Client 10.1.1, Server 3.1.2, UiAutomator2 6.7.7, Node.js 22.20.0, npm 10.9.3 |

## Выполнение

| ID | Проверка | Метод TestNG | Время, с | Результат |
|---|---|---|---:|---|
| W1 | Первая страница каталога | firstPageShowsTwentyDistinctBooks | 0.092 | Пройдена |
| W2 | Категория Travel | menuFiltersByCategory[0] | 0.922 | Пройдена |
| W2 | Категория Mystery | menuFiltersByCategory[1] | 1.760 | Пройдена |
| W3 | Переход между страницами | pagingForwardAndBackRestoresTheOriginalList | 1.595 | Пройдена |
| W4 | Цена, код и наличие книги | bookDetailsMatchCatalogAndShowStock | 0.556 | Пройдена |
| W5 | Переход из карточки в Poetry | breadcrumbReturnsToTheBooksOwnCategory | 1.350 | Пройдена |
| M1 | Язык при первом запуске | firstLaunchOpensLanguageSettingsWithEnglishAsPrimary | 4.103 | Пройдена |
| M2 | Заголовок открытой статьи Eiffel Tower | searchOpensCorrectArticle | 6.551 | Пройдена |
| M3 | Сообщение о пустой выдаче | unmatchedQueryShowsAnExplicitEmptyState | 3.858 | Пройдена |
| M4 | Повтор недавнего запроса | recentSearchRestoresQueryAndResults | 5.759 | Пройдена |
| M5 | Отмена и подтверждение очистки | historyIsOnlyClearedAfterConfirmation | 7.534 | Пройдена |
| M6 | Навигация после пропуска персонализации | skipPersonalizationOpensMainNavigation | 6.897 | Пройдена |

Время приведено по элементу `testcase` в XML Gradle. В общее время сборки также входят подготовка сессий, запуск драйверов и завершение приложений.

## Выгрузки Gradle

[CatalogTest.xml](reports/TEST-qa.tests.web.CatalogTest.xml) · [OnboardingTest.xml](reports/TEST-qa.tests.mobile.OnboardingTest.xml) · [SearchTest.xml](reports/TEST-qa.tests.mobile.SearchTest.xml)

Из XML исключены имя компьютера и потоки вывода, в которых могут встречаться локальные пути. Названия проверок, время, счётчики и результаты сохранены.

## Зависимость от сети

Во время отладки M2 английская Wikipedia временно перестала отвечать. Тест нажал Retry и сообщил об ошибке, когда второе подключение тоже не удалось. После восстановления доступа тест прошёл в составе полного набора. Для контрольного запуска использованы реальные данные сайта и приложения.

[Сценарии и команды запуска](../README.md) · [Критерии готовности](../TEST_PLAN.md)
