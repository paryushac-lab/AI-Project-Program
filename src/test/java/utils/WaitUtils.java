package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class WaitUtils {

    /**
     * Waits for an element to be visible in the DOM.
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator, int timeoutInSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for an element to be visible (using default explicit wait).
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisibility(driver, locator, ConfigReader.getExplicitWait());
    }

    /**
     * Waits for an element to be clickable.
     */
    public static WebElement waitForElementToBeClickable(WebDriver driver, By locator, int timeoutInSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for an element to be clickable (using default explicit wait).
     */
    public static WebElement waitForElementToBeClickable(WebDriver driver, By locator) {
        return waitForElementToBeClickable(driver, locator, ConfigReader.getExplicitWait());
    }

    /**
     * Waits for all elements in a list to be visible.
     */
    public static List<WebElement> waitForAllElementsVisible(WebDriver driver, By locator, int timeoutInSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /**
     * Waits for all elements in a list to be visible (using default explicit wait).
     */
    public static List<WebElement> waitForAllElementsVisible(WebDriver driver, By locator) {
        return waitForAllElementsVisible(driver, locator, ConfigReader.getExplicitWait());
    }

    /**
     * Waits for the page title to contain a specific string.
     */
    public static boolean waitForTitleContains(WebDriver driver, String titleFraction) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        return wait.until(ExpectedConditions.titleContains(titleFraction));
    }
}
