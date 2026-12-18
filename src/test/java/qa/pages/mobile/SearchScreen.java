package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class SearchScreen extends WikipediaScreen {
    private static final By QUERY = AppiumBy.id("search_src_text");
    private static final By CLEAR = AppiumBy.id("search_close_btn");
    private static final By RECENT_LIST = AppiumBy.id("recent_searches_recycler");
    private static final By DELETE = AppiumBy.id("recent_searches_delete_button");
    private static final By CANCEL = AppiumBy.id("android:id/button2");
    private static final By CONFIRM = AppiumBy.id("android:id/button1");
    private static final By EMPTY_HISTORY = AppiumBy.id("search_empty_message");
    private static final By NO_RESULTS = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"No results|No results for this search\")");

    public SearchScreen(WebDriver driver) {
        super(driver);
        visible(QUERY);
    }

    public void enterQuery(String query) {
        visible(QUERY).sendKeys(query);
        wait.until(ExpectedConditions.textToBe(QUERY, query));
    }

    public String query() {
        return text(QUERY);
    }

    private By result(String title) {
        // A result is a Compose text node. The editable query must never count as a hit.
        return AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.TextView\")"
                + ".text(\"" + title + "\")");
    }

    public String resultTitle(String title) {
        return onlineContent(result(title)).getText();
    }

    public ArticleScreen openResult(String title) {
        onlineContent(result(title)).click();
        return new ArticleScreen(driver);
    }

    public String noResultsMessage() {
        return onlineContent(NO_RESULTS).getText();
    }

    public void clearQuery() {
        click(CLEAR);
        visible(RECENT_LIST);
    }

    private By recentItem(String query) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\".*:id/recent_searches_recycler\")"
                + ".childSelector(new UiSelector().text(\"" + query + "\"))");
    }

    public String recentQuery(String query) {
        return text(recentItem(query));
    }

    public void repeatQuery(String query) {
        click(recentItem(query));
        wait.until(ExpectedConditions.textToBe(QUERY, query));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(RECENT_LIST));
    }

    public void cancelHistoryDeletion() {
        click(DELETE);
        click(CANCEL);
        visible(RECENT_LIST);
    }

    public void deleteHistory() {
        click(DELETE);
        click(CONFIRM);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(RECENT_LIST));
    }

    public String emptyHistoryMessage() {
        return text(EMPTY_HISTORY);
    }
}
