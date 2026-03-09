package tests;

import constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.ConfigReader;
import utils.DriverManager;
import utils.ReportManager;
import utils.ScreenshotUtils;

/**
 * Base Test Class - Parent class for all test classes
 *
 * This class contains common setup and teardown methods for all tests.
 * It handles:
 * - Browser initialization and cleanup
 * - Configuration loading
 * - Test reporting setup
 * - Screenshot capture on failure
 * - Logging configuration
 *
 * All test classes should extend this class to inherit common functionality.
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected static ConfigReader config;
    protected WebDriver driver;

    /**
     * Loads configuration file once before all tests
     * Initializes ExtentReports for test reporting
     */
    @BeforeSuite(alwaysRun = true)
    public void setupSuite() {
        try {
            logger.info("==================== TEST SUITE STARTING ====================");

            // Load configuration using ConfigReader singleton
            config = ConfigReader.getInstance();
            logger.info("Configuration loaded successfully");

            // Initialize ExtentReports
            ReportManager.initReports();
            logger.info("ExtentReports initialized successfully");

            logger.info("Suite setup completed successfully");

        } catch (Exception e) {
            logger.error("Failed to setup test suite: {}", e.getMessage(), e);
            throw new RuntimeException("Suite setup failed", e);
        }
    }

} catch (Exception e) {
        logger.error("Failed to setup test suite: {}", e.getMessage(), e);
        throw new RuntimeException("Suite setup failed", e);
        }
                }

/**
 * Initializes WebDriver before each test class
 *
 * @param browser Browser type (chrome, firefox, edge)
 */
@BeforeClass(alwaysRun = true)
@Parameters({"browser"})
public void setupClass(@Optional("chrome") String browser) {
    try {
        logger.info("==================== TEST CLASS STARTING ====================");
        logger.info("Initializing browser: {}", browser);

        // Get browser from config if not passed as parameter
        String browserType = browser != null ? browser : config.getBrowser();

        // Initialize WebDriver
        DriverManager.initializeDriver(browserType);
        driver = DriverManager.getDriver();

        // Navigate to base URL
        String baseUrl = config.getBaseUrl();
        driver.get(baseUrl);

        logger.info("Browser initialized and navigated to: {}", baseUrl);

    } catch (Exception e) {
        logger.error("Failed to setup test class: {}", e.getMessage(), e);
        throw new RuntimeException("Class setup failed", e);
    }
}

/**
 * Setup before each test method
 * Creates ExtentTest for current test
 *
 * @param result Test result object
 */
@BeforeMethod(alwaysRun = true)
public void setupMethod(ITestResult result) {
    try {
        logger.info("---------- TEST METHOD STARTING: {} ----------", result.getMethod().getMethodName());

        // Create test in report
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();

        if (description != null && !description.isEmpty()) {
            ReportManager.createTest(testName, description);
        } else {
            ReportManager.createTest(testName);
        }

        // Assign categories if available
        if (result.getMethod().getGroups().length > 0) {
            ReportManager.assignCategories(result.getMethod().getGroups());
        }

        // Assign author
        ReportManager.assignAuthor("SDET Framework");

        logger.info("Test method setup completed for: {}", testName);

    } catch (Exception e) {
        logger.error("Failed to setup test method: {}", e.getMessage(), e);
    }
}

/**
 * Teardown after each test method
 * Captures screenshot on failure
 *
 * @param result Test result object
 */
@AfterMethod(alwaysRun = true)
public void teardownMethod(ITestResult result) {
    try {
        String testName = result.getMethod().getMethodName();

        // Check test status and handle accordingly
        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                logger.info("Test PASSED: {}", testName);
                ReportManager.logPass("Test completed successfully");

                // Capture screenshot on pass if configured
                if (config.isScreenshotOnPass()) {
                    captureScreenshot(testName + "_PASS");
                }
                break;

            case ITestResult.FAILURE:
                logger.error("Test FAILED: {}", testName);
                logger.error("Failure reason: {}", result.getThrowable().getMessage());
                ReportManager.logFail("Test failed: " + result.getThrowable().getMessage());

                // Capture screenshot on failure
                if (config.isScreenshotOnFailure()) {
                    captureScreenshot(testName + "_FAIL");
                }
                break;

            case ITestResult.SKIP:
                logger.warn("Test SKIPPED: {}", testName);
                ReportManager.logSkip("Test skipped");
                break;

            default:
                logger.info("Test status: {}", result.getStatus());
        }

        // Remove test from thread local
        ReportManager.removeTest();

        logger.info("---------- TEST METHOD COMPLETED: {} ----------", testName);

    } catch (Exception e) {
        logger.error("Error in teardown method: {}", e.getMessage(), e);
    }
}

/**
 * Cleanup after each test class
 * Quits the browser
 */
@AfterClass(alwaysRun = true)
public void teardownClass() {
    try {
        logger.info("Closing browser and cleaning up resources");

        // Quit WebDriver
        DriverManager.quitDriver();

        logger.info("==================== TEST CLASS COMPLETED ====================");

    } catch (Exception e) {
        logger.error("Error during class teardown: {}", e.getMessage(), e);
    }
}

/**
 * Final cleanup after all tests
 * Flushes reports
 */
@AfterSuite(alwaysRun = true)
public void teardownSuite() {
    try {
        logger.info("Finalizing test reports");

        // Flush ExtentReports
        ReportManager.flushReports();

        // Clean up old screenshots if needed
        int daysToKeep = config.getPropertyAsInt("screenshot.retention.days", 7);
        int deletedCount = ScreenshotUtils.deleteOldScreenshots(daysToKeep);
        logger.info("Cleaned up {} old screenshots", deletedCount);

        logger.info("==================== TEST SUITE COMPLETED ====================");
        logger.info("Report available at: {}", ReportManager.getReportPath());

    } catch (Exception e) {
        logger.error("Error during suite teardown: {}", e.getMessage(), e);
    }
}

/**
 * Captures screenshot and attaches to report
 *
 * @param screenshotName Name for the screenshot
 */
protected void captureScreenshot(String screenshotName) {
    try {
        if (driver != null) {
            String screenshotPath = ScreenshotUtils.captureScreenshot(driver, screenshotName);
            if (screenshotPath != null) {
                ReportManager.attachScreenshot(screenshotPath);
                logger.info("Screenshot captured and attached to report: {}", screenshotName);
            }
        }
    } catch (Exception e) {
        logger.error("Failed to capture screenshot: {}", e.getMessage(), e);
    }
}

/**
 * Logs info message to both logger and report
 *
 * @param message Message to log
 */
protected void logInfo(String message) {
    logger.info(message);
    ReportManager.logInfo(message);
}

/**
 * Logs pass message to both logger and report
 *
 * @param message Message to log
 */
protected void logPass(String message) {
    logger.info("PASS: {}", message);
    ReportManager.logPass(message);
}

/**
 * Logs fail message to both logger and report
 *
 * @param message Message to log
 */
protected void logFail(String message) {
    logger.error("FAIL: {}", message);
    ReportManager.logFail(message);
}

/**
 * Logs warning message to both logger and report
 *
 * @param message Message to log
 */
protected void logWarning(String message) {
    logger.warn("WARNING: {}", message);
    ReportManager.logWarning(message);
}

/**
 * Gets the WebDriver instance
 *
 * @return WebDriver instance
 */
protected WebDriver getDriver() {
    return driver;
}
}
