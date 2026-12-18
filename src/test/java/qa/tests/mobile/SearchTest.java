package qa.tests.mobile;

import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import qa.config.Config;
import qa.pages.mobile.ArticleScreen;
import qa.pages.mobile.SearchScreen;

import java.net.MalformedURLException;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class SearchTest extends WikipediaTestBase {
    private SearchScreen search;

    @BeforeMethod
    public void openSearch() throws MalformedURLException {
        // Use the app's Android share target so search is independent of onboarding and feed content.
        startWikipedia(new UiAutomator2Options()
                .setAppActivity(Config.get("mobile.searchActivity"))
                .setIntentAction("android.intent.action.SEND")
                .setIntentCategory("android.intent.category.DEFAULT")
                .setOptionalIntentArguments("-t text/plain"));
        search = new SearchScreen(driver);
    }

    @Test
    public void searchOpensCorrectArticle() {
        search.enterQuery("Eiffel Tow");
        ArticleScreen article = search.openResult("Eiffel Tower");
        assertEquals(article.heading(), "Eiffel Tower");
    }

    @Test
    public void unmatchedQueryShowsAnExplicitEmptyState() {
        String query = "Qzxvktrfpwlm982451653";
        search.enterQuery(query);
        assertTrue(search.noResultsMessage().startsWith("No results"));
        assertEquals(search.query(), query);
    }

    @Test
    public void recentSearchRestoresQueryAndResults() {
        String query = "Mount Ever";
        search.enterQuery(query);
        assertEquals(search.resultTitle("Mount Everest"), "Mount Everest");
        search.clearQuery();
        assertEquals(search.recentQuery(query), query);
        search.repeatQuery(query);
        assertEquals(search.query(), query);
        assertEquals(search.resultTitle("Mount Everest"), "Mount Everest");
    }

    @Test
    public void historyIsOnlyClearedAfterConfirmation() {
        String query = "Saturn";
        search.enterQuery(query);
        search.clearQuery();
        assertEquals(search.recentQuery(query), query);
        search.cancelHistoryDeletion();
        assertEquals(search.recentQuery(query), query, "Cancel must preserve the query");
        search.deleteHistory();
        assertEquals(search.emptyHistoryMessage(), "Search Wikipedia in more languages");
    }
}
