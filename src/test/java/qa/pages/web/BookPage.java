package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import qa.pages.UiPage;

public final class BookPage extends UiPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By STOCK = By.cssSelector(".product_main .availability");
    private static final By UPC = By.xpath("//table//tr[th='UPC']/td");
    private static final By CATEGORY = By.cssSelector(".breadcrumb li:nth-last-child(2) a");

    BookPage(WebDriver driver) {
        super(driver);
        visible(TITLE);
    }

    public String title() {
        return text(TITLE);
    }

    public String price() {
        return text(PRICE);
    }

    public String stock() {
        return text(STOCK);
    }

    public String upc() {
        return text(UPC);
    }

    public String category() {
        return text(CATEGORY);
    }

    public CatalogPage openCategory() {
        click(CATEGORY);
        return new CatalogPage(driver);
    }
}
