package utils;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class to capture and store screenshots during test execution.
 */
public class ScreenshotUtils {
    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);

    /**
     * Captures a screenshot and saves it to the /Screenshots directory.
     * Returns the absolute path of the saved screenshot.
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            logger.warn("WebDriver instance is null. Cannot capture screenshot.");
            return "";
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = testName + "_" + timestamp + ".png";
        
        // Save directly under the project root's /Screenshots directory
        String directory = System.getProperty("user.dir") + "/Screenshots/";
        File dirFile = new File(directory);
        if (!dirFile.exists()) {
            dirFile.mkdirs();
        }

        String destinationPath = directory + fileName;
        File sourceFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        File destinationFile = new File(destinationPath);

        try {
            FileUtils.copyFile(sourceFile, destinationFile);
            logger.info("Screenshot successfully captured and saved at: {}", destinationPath);
            return destinationPath;
        } catch (IOException e) {
            logger.error("Exception occurred while saving screenshot: ", e);
            return "";
        }
    }
}
