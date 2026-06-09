package listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.MediaEntityBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import reports.ExtentManager;
import utils.DriverFactory;
import utils.ScreenshotUtils;

/**
 * TestNG Listener class to monitor test runs and log execution status to Extent Reports.
 */
public class TestListener implements ITestListener {
    private static final Logger logger = LogManager.getLogger(TestListener.class);
    
    // ThreadLocal to maintain thread safety during parallel execution of reporting nodes
    private static final ThreadLocal<ExtentTest> testNode = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        logger.info("Test Execution Suite '{}' started.", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        logger.info("Test Execution Suite '{}' finished.", context.getName());
        ExtentManager.getReportInstance().flush();
        logger.info("Extent report flushed successfully.");
    }

    @Override
    public void onTestStart(ITestResult result) {
        logger.info("Starting Test Case: {}", result.getMethod().getMethodName());
        ExtentTest test = ExtentManager.getReportInstance().createTest(
                result.getMethod().getMethodName(), 
                result.getMethod().getDescription()
        );
        testNode.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        logger.info("Test Case Passed: {}", result.getMethod().getMethodName());
        testNode.get().log(Status.PASS, "Test Case '" + result.getMethod().getMethodName() + "' Passed.");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        logger.error("Test Case Failed: {}", result.getMethod().getMethodName());
        logger.error("Failure Details: ", result.getThrowable());

        testNode.get().log(Status.FAIL, "Test Failed: " + result.getThrowable().getMessage());
        testNode.get().fail(result.getThrowable());

        // Capture screenshot on failure, assertion failure or unexpected exception
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                String screenshotPath = ScreenshotUtils.captureScreenshot(driver, result.getMethod().getMethodName());
                if (!screenshotPath.isEmpty()) {
                    testNode.get().fail("Failure Screenshot: ", 
                            MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                }
            } catch (Exception e) {
                logger.error("Failed to capture and attach screenshot: ", e);
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logger.warn("Test Case Skipped: {}", result.getMethod().getMethodName());
        testNode.get().log(Status.SKIP, "Test Case Skipped: " + result.getThrowable().getMessage());
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Not used
    }

    /**
     * Reusable static logger utility to write messages directly to the active Extent Report node.
     */
    public static void log(Status status, String details) {
        if (testNode.get() != null) {
            testNode.get().log(status, details);
        }
    }
}
