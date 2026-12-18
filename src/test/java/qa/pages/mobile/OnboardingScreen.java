package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import qa.pages.UiPage;

public final class OnboardingScreen extends UiPage {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By INTRO = label("All the world's knowledge");
    private static final By PRIVACY = label("Data & Privacy");
    private static final By LANGUAGES = label("Read in more than 300 languages");
    private static final By SKIP = label("Skip");
    private static final By EDIT_LANGUAGES = label("Add or edit your languages");
    private static final By LANGUAGE_LIST = AppiumBy.id("wikipedia_languages_recycler");
    private static final By LANGUAGE_NAME = AppiumBy.id("wiki_language_title");

    public OnboardingScreen(WebDriver driver) {
        super(driver);
        visible(INTRO);
    }

    private static By label(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
    }

    public void advanceToLanguages() {
        click(FORWARD);
        visible(PRIVACY);
        click(FORWARD);
        visible(LANGUAGES);
    }

    public String openEditorAndReadPrimaryLanguage() {
        click(EDIT_LANGUAGES);
        visible(LANGUAGE_LIST);
        return text(LANGUAGE_NAME);
    }

    public HomeScreen skipPersonalization() {
        click(FORWARD);
        click(SKIP);
        return new HomeScreen(driver);
    }
}
