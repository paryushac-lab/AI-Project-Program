package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import utils.ConfigReader;
import utils.DriverFactory;
import utils.ExcelUtils;

import java.time.Duration;

public class BaseTest {
    private static final Logger logger = LogManager.getLogger(BaseTest.class);

    @BeforeSuite
    public void setupSuite() {
        logger.info("Initializing Test Suite Execution");
        // Dynamically ensure test data Excel exists in resources path
        String testDataPath = System.getProperty("user.dir") + "/src/test/resources/TestData.xlsx";
        ExcelUtils.createSampleExcelIfNotExist(testDataPath, "TravelBooks");
    }

    @BeforeClass
    public void setUp() {
        String browser = ConfigReader.getBrowser();
        boolean headless = ConfigReader.isHeadless();
        String url = ConfigReader.getUrl();
        int implicitWait = ConfigReader.getImplicitWait();

        logger.info("Setting up WebDriver: Browser = {}, Headless = {}", browser, headless);
        
        WebDriver driver = DriverFactory.initDriver(browser, headless);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        
        logger.info("Navigating to URL: {}", url);
        driver.get(url);
    }

    @AfterClass
    public void tearDown() {
        logger.info("Tearing down WebDriver instance");
        DriverFactory.quitDriver();
    }

    /**
     * Helper to retrieve current driver instance in child test classes.
     */
    public WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
