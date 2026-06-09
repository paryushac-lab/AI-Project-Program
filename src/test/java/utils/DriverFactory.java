package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class DriverFactory {
    private static final Logger logger = LogManager.getLogger(DriverFactory.class);
    
    // ThreadLocal to support parallel test execution
    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    /**
     * Initializes and returns the WebDriver based on browser and headless options.
     */
    public static synchronized WebDriver initDriver(String browser, boolean headless) {
        logger.info("Initializing WebDriver for browser: {} | Headless: {}", browser, headless);
        
        if (tlDriver.get() == null) {
            WebDriver driver;
            switch (browser.toLowerCase()) {
                case "chrome":
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (headless) {
                        chromeOptions.addArguments("--headless=new");
                    }
                    chromeOptions.addArguments("--start-maximized");
                    chromeOptions.addArguments("--disable-gpu");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                    driver = new ChromeDriver(chromeOptions);
                    break;

                case "firefox":
                    WebDriverManager.firefoxdriver().setup();
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    if (headless) {
                        firefoxOptions.addArguments("-headless");
                    }
                    driver = new FirefoxDriver(firefoxOptions);
                    break;

                case "edge":
                    WebDriverManager.edgedriver().setup();
                    EdgeOptions edgeOptions = new EdgeOptions();
                    if (headless) {
                        edgeOptions.addArguments("--headless=new");
                    }
                    edgeOptions.addArguments("--start-maximized");
                    driver = new EdgeDriver(edgeOptions);
                    break;

                default:
                    logger.error("Unsupported browser: {}. Falling back to Chrome.", browser);
                    WebDriverManager.chromedriver().setup();
                    driver = new ChromeDriver();
            }
            tlDriver.set(driver);
            logger.info("WebDriver initialized successfully for thread: {}", Thread.currentThread().getName());
        }
        return getDriver();
    }

    /**
     * Retrieves the ThreadLocal WebDriver instance.
     */
    public static synchronized WebDriver getDriver() {
        return tlDriver.get();
    }

    /**
     * Quits the browser and cleans up the thread local driver instance.
     */
    public static synchronized void quitDriver() {
        if (tlDriver.get() != null) {
            logger.info("Quitting WebDriver for thread: {}", Thread.currentThread().getName());
            try {
                tlDriver.get().quit();
            } catch (Exception e) {
                logger.error("Exception occurred while quitting driver: ", e);
            } finally {
                tlDriver.remove();
            }
        }
    }
}
