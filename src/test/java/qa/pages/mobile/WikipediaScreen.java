package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import qa.pages.UiPage;

abstract class WikipediaScreen extends UiPage {
    private static final By CONNECTION_ERROR = AppiumBy.androidUIAutomator(
            "new UiSelector().textStartsWith(\"Cannot connect to\")");
    private static final By RETRY = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i)retry\")");

    protected WikipediaScreen(WebDriver driver) {
        super(driver);
    }

    protected WebElement onlineContent(By locator) {
        var offline = ExpectedConditions.visibilityOfElementLocated(CONNECTION_ERROR);
        var response = ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(locator), offline);
        wait.until(response);
        // Only a connection error offers this recovery. Missing content must fail the test.
        if (offline.apply(driver) != null) {
            System.out.println("Wikipedia reported a connection error. Tapping Retry once.");
            click(RETRY);
            wait.until(ExpectedConditions.invisibilityOfElementLocated(CONNECTION_ERROR));
            wait.until(response);
            if (offline.apply(driver) != null) {
                throw new WebDriverException("Wikipedia is still offline after Retry: " + text(CONNECTION_ERROR));
            }
        }
        return visible(locator);
    }
}
