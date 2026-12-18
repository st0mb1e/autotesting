package qa.tests.mobile;

import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import qa.config.Config;
import qa.pages.mobile.OnboardingScreen;

import java.net.MalformedURLException;
import java.util.List;

import static org.testng.Assert.assertEquals;

public class OnboardingTest extends WikipediaTestBase {
    @BeforeMethod
    public void launchApp() throws MalformedURLException {
        startWikipedia(new UiAutomator2Options().setAppActivity(Config.get("mobile.mainActivity")));
    }

    @Test
    public void firstLaunchOpensLanguageSettingsWithEnglishAsPrimary() {
        OnboardingScreen onboarding = new OnboardingScreen(driver);
        onboarding.advanceToLanguages();
        assertEquals(onboarding.openEditorAndReadPrimaryLanguage(), "English");
    }

    @Test
    public void skipPersonalizationOpensMainNavigation() {
        OnboardingScreen onboarding = new OnboardingScreen(driver);
        onboarding.advanceToLanguages();
        assertEquals(onboarding.skipPersonalization().navigationItems(),
                List.of("Home", "Saved", "Search", "Activity", "More"));
    }
}
