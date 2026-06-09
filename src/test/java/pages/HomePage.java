package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

import java.util.List;

/**
 * HomePage class representing the books.toscrape.com home page.
 */
public class HomePage extends BasePage {
    private static final Logger logger = LogManager.getLogger(HomePage.class);

    // CSS Selectors
    private final By sidebarTitleLocator = By.cssSelector(".side_categories");
    private final By categoryLinksLocator = By.cssSelector(".side_categories > ul > li > ul > li > a");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Checks if the side category list is displayed on the Home Page.
     */
    public boolean isSidebarDisplayed() {
        logger.info("Checking for the presence of the sidebar container using CSS Selector");
        try {
            WebElement sidebar = WaitUtils.waitForVisibility(driver, sidebarTitleLocator);
            return sidebar.isDisplayed();
        } catch (Exception e) {
            logger.error("Sidebar container not found or displayed on HomePage: ", e);
            return false;
        }
    }

    /**
     * Navigates to the Travel Category by filtering lists with Java Streams.
     */
    public TravelPage clickTravelCategory() {
        logger.info("Locating category links using CSS Selector");
        List<WebElement> categoryLinks = WaitUtils.waitForAllElementsVisible(driver, categoryLinksLocator);

        // Find the 'Travel' link using Java Streams
        WebElement travelLink = categoryLinks.stream()
                .filter(link -> link.getText().trim().equalsIgnoreCase("Travel"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Travel category link could not be found in sidebar!"));

        logger.info("Travel link identified. Clicking to navigate.");
        travelLink.click();
        
        return new TravelPage(driver);
    }
}
