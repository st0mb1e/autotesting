package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class ArticleScreen extends WikipediaScreen {
    private static final By TOOLBAR = AppiumBy.id("page_toolbar");
    // The title precedes the short description. The article body can repeat the same text.
    private static final By HEADING = By.xpath(
            "//*[@resource-id='pcs-edit-section-title-description']/preceding-sibling::android.view.View[1]");

    ArticleScreen(WebDriver driver) {
        super(driver);
        visible(TOOLBAR);
    }

    public String heading() {
        return onlineContent(HEADING).getText().strip();
    }
}
