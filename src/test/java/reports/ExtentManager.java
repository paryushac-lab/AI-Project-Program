package reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.ConfigReader;

import java.io.File;

public class ExtentManager {
    private static final Logger logger = LogManager.getLogger(ExtentManager.class);
    private static ExtentReports extent;

    /**
     * Retrieves or initializes the ExtentReports instance.
     */
    public static synchronized ExtentReports getReportInstance() {
        if (extent == null) {
            logger.info("Initializing Extent Reports");
            extent = new ExtentReports();

            String reportPath = System.getProperty("user.dir") + "/" + ConfigReader.getProperty("report.path");
            
            // Create reports directory if it doesn't exist
            File file = new File(reportPath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            
            // Configuration for modern dark theme report
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle(ConfigReader.getProperty("report.title"));
            sparkReporter.config().setReportName(ConfigReader.getProperty("report.name"));
            sparkReporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

            extent.attachReporter(sparkReporter);

            // Add Environment Details
            extent.setSystemInfo("Application Under Test", ConfigReader.getUrl());
            extent.setSystemInfo("Operating System", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("Test Runner", "TestNG");
            extent.setSystemInfo("Author", "Senior Selenium Automation Architect");
            logger.info("Extent Reports initialized successfully at: {}", reportPath);
        }
        return extent;
    }
}
