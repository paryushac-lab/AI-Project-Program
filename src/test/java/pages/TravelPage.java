package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * TravelPage class representing the Travel category page.
 */
public class TravelPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(TravelPage.class);

    // CSS Selectors
    private final By categoryHeaderLocator = By.cssSelector(".page-header h1");
    private final By productPodsLocator = By.cssSelector("article.product_pod");
    private final By bookTitleLinksLocator = By.cssSelector("article.product_pod h3 a");
    private final By bookPricesLocator = By.cssSelector("article.product_pod p.price_color");

    public TravelPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Checks if the Travel category header is visible and correct.
     */
    public boolean isHeaderDisplayed() {
        logger.info("Verifying Travel page header display using CSS Selector");
        try {
            WebElement header = WaitUtils.waitForVisibility(driver, categoryHeaderLocator);
            return header.isDisplayed() && header.getText().trim().equalsIgnoreCase("Travel");
        } catch (Exception e) {
            logger.error("Travel category header check failed: ", e);
            return false;
        }
    }

    /**
     * Extracts all books on the page and maps them to Book POJOs using Java Streams.
     */
    public List<Book> getAllBooks() {
        logger.info("Extracting book details from product cards on page");
        WaitUtils.waitForAllElementsVisible(driver, productPodsLocator);

        List<WebElement> titleElements = driver.findElements(bookTitleLinksLocator);
        List<WebElement> priceElements = driver.findElements(bookPricesLocator);

        int count = Math.min(titleElements.size(), priceElements.size());
        logger.info("Found {} book entities", count);

        // Convert lists into Book objects using Java Streams IntStream mapping
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    String title = titleElements.get(i).getAttribute("title");
                    if (title == null || title.isEmpty()) {
                        title = titleElements.get(i).getText().trim();
                    }
                    String price = priceElements.get(i).getText().trim();
                    return new Book(title, price);
                })
                .collect(Collectors.toList());
    }

    /**
     * Verifies that each book card contains an Image, Name, Price, and Availability indicator.
     * Implements Java Streams to assert details.
     */
    public boolean verifyBookCardsElementsPresence() {
        logger.info("Verifying structural components in all book cards");
        List<WebElement> pods = WaitUtils.waitForAllElementsVisible(driver, productPodsLocator);

        if (pods.isEmpty()) {
            logger.warn("No book cards found to validate!");
            return false;
        }

        // Apply Java Streams to check all product pods
        return pods.stream().allMatch(pod -> {
            boolean hasImage = !pod.findElements(By.cssSelector(".image_container img")).isEmpty();
            boolean hasName = !pod.findElements(By.cssSelector("h3 a")).isEmpty();
            boolean hasPrice = !pod.findElements(By.cssSelector("p.price_color")).isEmpty();
            boolean hasAvailability = !pod.findElements(By.cssSelector("p.instock.availability")).isEmpty();
            
            boolean isValid = hasImage && hasName && hasPrice && hasAvailability;
            if (!isValid) {
                logger.error("Book card failed validation checks. Image: {}, Name: {}, Price: {}, Availability: {}",
                        hasImage, hasName, hasPrice, hasAvailability);
            }
            return isValid;
        });
    }
}
