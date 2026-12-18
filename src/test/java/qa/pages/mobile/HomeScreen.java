package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import qa.pages.UiPage;

import java.util.List;

public final class HomeScreen extends UiPage {
    private static final By NAVIGATION = AppiumBy.id("main_nav_bar");
    private static final By LABELS = AppiumBy.className("android.widget.TextView");

    HomeScreen(WebDriver driver) {
        super(driver);
        visible(NAVIGATION);
    }

    public List<String> navigationItems() {
        return wait.until(ExpectedConditions.presenceOfNestedElementsLocatedBy(NAVIGATION, LABELS))
                .stream().map(WebElement::getText).toList();
    }
}
