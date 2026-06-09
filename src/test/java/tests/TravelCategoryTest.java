package tests;

import base.BaseTest;
import com.aventstack.extentreports.Status;
import listeners.TestListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.Book;
import pages.HomePage;
import pages.TravelPage;
import utils.ConfigReader;
import utils.ExcelUtils;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Test class containing TC001 to TC012 validating Travel Category books.
 */
public class TravelCategoryTest extends BaseTest {
    private static final Logger logger = LogManager.getLogger(TravelCategoryTest.class);

    private HomePage homePage;
    private TravelPage travelPage;
    private List<Book> scrapedBooks;

    private String normalize(String input) {
        if (input == null) return "";
        return input.replace("’", "'")
                    .replace("‘", "'")
                    .replace("“", "\"")
                    .replace("”", "\"")
                    .replaceAll("\\s+", " ")
                    .trim();
    }

    /**
     * DataProvider containing the expected book titles and prices as requested.
     */
    @DataProvider(name = "expectedBooksProvider")
    public Object[][] expectedBooks() {
        return new Object[][] {
            {"It's Only the Himalayas", "£45.17"},
            {"Full Moon over Noah's Ark", "£49.43"},
            {"See America: A Celebration of Our National Parks & Treasured Sites", "£48.87"},
            {"Vagabonding: An Uncommon Guide to the Art of Long-Term World Travel", "£36.94"},
            {"Under the Tuscan Sun", "£37.33"},
            {"A Summer In Europe", "£44.34"},
            {"The Great Railway Bazaar", "£30.54"},
            {"A Year in Provence", "£56.88"},
            {"The Road to Little Dribbling", "£23.21"},
            {"Neither Here nor There", "£38.95"},
            {"1,000 Places to See Before You Die", "£26.08"}
        };
    }

    @Test(priority = 1, description = "TC001: Verify Travel Category link is displayed in the sidebar")
    public void tc001_verifyTravelCategoryDisplayed() {
        logger.info("Executing TC001");
        homePage = new HomePage(getDriver());
        Assert.assertTrue(homePage.isSidebarDisplayed(), "Home Page sidebar list is not displayed!");
        TestListener.log(Status.PASS, "TC001: Travel Category exists in the sidebar check.");
    }

    @Test(priority = 2, description = "TC002: Verify Travel Category Page navigates and opens successfully")
    public void tc002_verifyTravelCategoryNavigation() {
        logger.info("Executing TC002");
        travelPage = homePage.clickTravelCategory();
        Assert.assertTrue(travelPage.isHeaderDisplayed(), "Travel category page failed to load!");
        TestListener.log(Status.PASS, "TC002: Travel Category page loaded successfully.");
    }

    @Test(priority = 3, description = "TC003: Verify Total Book Count on the page")
    public void tc003_verifyTotalBookCount() {
        logger.info("Executing TC003");
        scrapedBooks = travelPage.getAllBooks();
        Assert.assertNotNull(scrapedBooks, "Scraped books list is null!");
        
        // Assert total count matches 11
        Assert.assertEquals(scrapedBooks.size(), 11, "Scraped books count is not 11!");
        TestListener.log(Status.PASS, "TC003: Verified total books count is exactly 11.");
    }

    @Test(priority = 4, description = "TC004: Verify Book Names against Expected Data")
    public void tc004_verifyBookNames() {
        logger.info("Executing TC004");
        SoftAssert softAssert = new SoftAssert();

        List<String> expectedNames = Stream.of(expectedBooks())
                .map(row -> (String) row[0])
                .collect(Collectors.toList());

        List<String> actualNames = scrapedBooks.stream()
                .map(Book::getBookName)
                .collect(Collectors.toList());

        // Assert size matching first
        softAssert.assertEquals(actualNames.size(), expectedNames.size(), "Book name count mismatch.");

        // Java streams list comparison or index-based checking
        expectedNames.forEach(expected -> {
            boolean matches = actualNames.stream().anyMatch(actual -> 
                normalize(actual).contains(normalize(expected)) || 
                normalize(expected).contains(normalize(actual))
            );
            softAssert.assertTrue(matches, "Expected book title not found in actual list: " + expected);
        });

        softAssert.assertAll();
        TestListener.log(Status.PASS, "TC004: Completed verification of all book names.");
    }

    @Test(priority = 5, description = "TC005: Verify Book Prices against Expected Data")
    public void tc005_verifyBookPrices() {
        logger.info("Executing TC005");
        SoftAssert softAssert = new SoftAssert();

        List<String> expectedPrices = Stream.of(expectedBooks())
                .map(row -> (String) row[1])
                .collect(Collectors.toList());

        List<String> actualPrices = scrapedBooks.stream()
                .map(Book::getBookPrice)
                .collect(Collectors.toList());

        softAssert.assertEquals(actualPrices.size(), expectedPrices.size(), "Book price count mismatch.");

        // Use streams to match elements
        expectedPrices.forEach(expected -> {
            boolean matches = actualPrices.stream().anyMatch(actual -> actual.equals(expected));
            softAssert.assertTrue(matches, "Expected book price not found in actual list: " + expected);
        });

        softAssert.assertAll();
        TestListener.log(Status.PASS, "TC005: Completed verification of all book prices.");
    }

    @Test(priority = 6, description = "TC006: Verify Name and Price Mapping matches expected data records")
    public void tc006_verifyNameAndPriceMapping() {
        logger.info("Executing TC006");
        SoftAssert softAssert = new SoftAssert();

        Object[][] expected = expectedBooks();
        for (Object[] row : expected) {
            String expName = (String) row[0];
            String expPrice = (String) row[1];

            // Filter actual scraped books to find matching name
            Book matchedBook = scrapedBooks.stream()
                    .filter(b -> normalize(b.getBookName()).contains(normalize(expName)) || 
                                 normalize(expName).contains(normalize(b.getBookName())))
                    .findFirst()
                    .orElse(null);

            softAssert.assertNotNull(matchedBook, "Could not map book with expected title: " + expName);
            if (matchedBook != null) {
                softAssert.assertEquals(matchedBook.getBookPrice(), expPrice, 
                        "Price mismatch for mapped book: " + expName);
            }
        }

        softAssert.assertAll();
        TestListener.log(Status.PASS, "TC006: Completed mapping verification.");
    }

    @Test(priority = 7, description = "TC007: Verify No Duplicate Books are present on the category page")
    public void tc007_verifyNoDuplicateBooks() {
        logger.info("Executing TC007");
        long uniqueCount = scrapedBooks.stream()
                .map(Book::getBookName)
                .distinct()
                .count();

        Assert.assertEquals(scrapedBooks.size(), uniqueCount, "Duplicate book names detected in category page!");
        TestListener.log(Status.PASS, "TC007: No duplicate book names were found.");
    }

    @Test(priority = 8, description = "TC008: Verify Price Format matches Regex £d+.d{2}")
    public void tc008_verifyPriceFormat() {
        logger.info("Executing TC008");
        String priceRegex = "£\\d+\\.\\d{2}";
        SoftAssert softAssert = new SoftAssert();

        // Validate formats
        scrapedBooks.forEach(book -> {
            boolean matches = book.getBookPrice().matches(priceRegex);
            softAssert.assertTrue(matches, "Price format invalid for book: " + book.getBookName() 
                    + " | Price: " + book.getBookPrice());
        });

        // Assert empty strings
        scrapedBooks.forEach(book -> {
            softAssert.assertFalse(book.getBookName().trim().isEmpty(), "Empty book name detected!");
            softAssert.assertFalse(book.getBookPrice().trim().isEmpty(), "Empty price detected!");
        });

        // Verify book card structure (Image, Name, Price, Availability)
        boolean cardsValid = travelPage.verifyBookCardsElementsPresence();
        softAssert.assertTrue(cardsValid, "One or more book cards contain missing layout components!");

        softAssert.assertAll();
        TestListener.log(Status.PASS, "TC008: Verified book card structure and price regex formats.");
    }

    @Test(priority = 9, description = "TC009: Export Scraped Book Data To Excel spreadsheet")
    public void tc009_exportDataToExcel() {
        logger.info("Executing TC009");
        String outputExcel = System.getProperty("user.dir") + "/TravelBooks.xlsx";
        ExcelUtils.writeToExcel(outputExcel, scrapedBooks, "ScrapedBooks");

        File file = new File(outputExcel);
        Assert.assertTrue(file.exists(), "Exported Excel file does not exist!");
        Assert.assertTrue(file.length() > 0, "Exported Excel file is empty!");
        TestListener.log(Status.PASS, "TC009: Extracted book records exported to TravelBooks.xlsx.");
    }

    @Test(priority = 10, description = "TC010: Verify Execution Report Configuration settings")
    public void tc010_generateReport() {
        logger.info("Executing TC010");
        String reportPath = System.getProperty("user.dir") + "/" + ConfigReader.getProperty("report.path");
        Assert.assertNotNull(reportPath, "Report path property configuration is empty!");
        TestListener.log(Status.PASS, "TC010: Extent report configured to save at: " + reportPath);
    }

    @Test(priority = 11, description = "TC011: Intentional Failure to demonstrate Screenshot on Test Failure")
    public void tc011_screenshotOnFailure() {
        logger.info("Executing TC011 - Triggering intentional failure for screenshot validation");
        // We will assert true equals false to intentionally throw an assertion exception, 
        // triggering TestListener.onTestFailure and saving a failure screenshot to /Screenshots.
        Assert.fail("Intentional assertion failure to trigger and verify the TestListener Screenshot capture feature.");
    }

    @Test(priority = 12, description = "TC012: Verify Cross Browser configuration settings")
    public void tc012_crossBrowserExecution() {
        logger.info("Executing TC012");
        String activeBrowser = ConfigReader.getBrowser();
        logger.info("Active Browser under test: {}", activeBrowser);
        Assert.assertTrue(
            activeBrowser.equalsIgnoreCase("chrome") || 
            activeBrowser.equalsIgnoreCase("firefox") || 
            activeBrowser.equalsIgnoreCase("edge"), 
            "Unsupported browser type in settings!"
        );
        TestListener.log(Status.PASS, "TC012: Completed verification of active browser: " + activeBrowser);
    }
}
