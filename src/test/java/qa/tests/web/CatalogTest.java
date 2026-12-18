package qa.tests.web;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import qa.config.Config;
import qa.pages.web.BookPage;
import qa.pages.web.CatalogPage;
import qa.tests.UiTest;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CatalogTest extends UiTest {
    private static final String BOOK = "A Light in the Attic";
    private CatalogPage catalog;

    @BeforeClass
    public void resolveChromeDriver() {
        String cache = ".gradle/webdrivers";
        WebDriverManager.chromedriver().cachePath(cache).resolutionCachePath(cache).setup();
    }

    @BeforeMethod
    public void openCatalog() {
        ChromeOptions options = new ChromeOptions().addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(Config.get("web.headless"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        catalog = CatalogPage.open(driver);
    }

    @Test
    public void firstPageShowsTwentyDistinctBooks() {
        assertEquals(catalog.heading(), "All products");
        assertEquals(catalog.pageCounter(), "Page 1 of 50");
        List<String> titles = catalog.titles();
        assertEquals(titles.size(), 20);
        assertEquals(new HashSet<>(titles).size(), 20, "Duplicate books on first page");
        assertTrue(titles.contains(BOOK), "Missing full book title");
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
                {"Travel", "It's Only the Himalayas", 11},
                {"Mystery", "Sharp Objects", 20}
        };
    }

    @Test(dataProvider = "categories")
    public void menuFiltersByCategory(String category, String expectedBook, int displayed) {
        CatalogPage filtered = catalog.chooseCategory(category);
        assertEquals(filtered.heading(), category);
        List<String> titles = filtered.titles();
        assertEquals(titles.size(), displayed);
        assertTrue(titles.contains(expectedBook), "Missing " + expectedBook);
        assertFalse(titles.contains(BOOK), "Poetry book leaked into " + category);
    }

    @Test
    public void pagingForwardAndBackRestoresTheOriginalList() {
        List<String> original = catalog.titles();
        CatalogPage second = catalog.nextPage();
        assertEquals(second.pageCounter(), "Page 2 of 50");
        List<String> next = second.titles();
        assertEquals(next.size(), 20);
        assertTrue(Collections.disjoint(original, next), "Repeated results on page 2");
        CatalogPage first = second.previousPage();
        assertEquals(first.pageCounter(), "Page 1 of 50");
        assertEquals(first.titles(), original, "Order changed after navigating back");
    }

    @Test
    public void bookDetailsMatchCatalogAndShowStock() {
        String price = catalog.priceOf(BOOK);
        BookPage book = catalog.openBook(BOOK);
        assertEquals(book.title(), BOOK);
        assertEquals(book.upc(), "a897fe39b1053632");
        assertEquals(price, "£51.77");
        assertEquals(book.price(), price, "Price differs from the listing");
        assertEquals(book.stock(), "In stock (22 available)");
    }

    @Test
    public void breadcrumbReturnsToTheBooksOwnCategory() {
        BookPage book = catalog.openBook(BOOK);
        assertEquals(book.category(), "Poetry");
        CatalogPage poetry = book.openCategory();
        assertEquals(poetry.heading(), "Poetry");
        assertTrue(poetry.titles().contains(BOOK), "Book missing from its own category");
    }
}
