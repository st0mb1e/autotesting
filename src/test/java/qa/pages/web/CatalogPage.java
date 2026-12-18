package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import qa.config.Config;
import qa.pages.UiPage;

import java.util.List;

public final class CatalogPage extends UiPage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By TITLES = By.cssSelector(".product_pod h3 a[title]");
    private static final By COUNTER = By.cssSelector(".pager .current");
    private static final By NEXT = By.cssSelector(".pager .next a");
    private static final By PREVIOUS = By.cssSelector(".pager .previous a");
    private static final By PRICE = By.cssSelector(".price_color");
    private static final By TITLE_LINK = By.cssSelector("h3 a");

    CatalogPage(WebDriver driver) {
        super(driver);
        visible(HEADING);
        visible(TITLES);
    }

    public static CatalogPage open(WebDriver driver) {
        driver.get(Config.get("web.url"));
        return new CatalogPage(driver);
    }

    public String heading() {
        return text(HEADING);
    }

    public String pageCounter() {
        return text(COUNTER);
    }

    public List<String> titles() {
        // The catalogue truncates the visible text of long titles.
        return driver.findElements(TITLES).stream()
                .map(link -> link.getDomAttribute("title"))
                .toList();
    }

    public CatalogPage chooseCategory(String category) {
        return follow(By.linkText(category));
    }

    public CatalogPage nextPage() {
        return follow(NEXT);
    }

    public CatalogPage previousPage() {
        return follow(PREVIOUS);
    }

    private CatalogPage follow(By link) {
        WebElement oldHeading = visible(HEADING);
        click(link);
        wait.until(ExpectedConditions.stalenessOf(oldHeading));
        return new CatalogPage(driver);
    }

    private WebElement card(String title) {
        return visible(By.cssSelector(".product_pod:has(h3 a[title=\"" + title + "\"])"));
    }

    public String priceOf(String title) {
        return card(title).findElement(PRICE).getText();
    }

    public BookPage openBook(String title) {
        card(title).findElement(TITLE_LINK).click();
        return new BookPage(driver);
    }
}
