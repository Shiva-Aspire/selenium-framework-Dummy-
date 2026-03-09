package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * ReportManager - Manages ExtentReports for test execution reporting
 *
 * Features:
 * - Thread-safe test reporting
 * - HTML report generation
 * - Screenshot attachment
 * - Test categorization
 * - System information capture
 * - Beautiful and interactive reports
 * - Support for parallel execution
 *
 * @author SDET Framework Team
 * @version 1.0
 */
public final class ReportManager {

    private static final Logger logger = LogManager.getLogger(ReportManager.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    private static String reportPath;

    // Private constructor to prevent instantiation
    private ReportManager() {
        throw new UnsupportedOperationException("ReportManager is a utility class and cannot be instantiated");
    }

    /**
     * Initializes ExtentReports with configuration
     */
    public static void initReports() {
        if (extentReports == null) {
            try {
                // Create report directory if not exists
                createReportDirectory();

                // Generate report filename with timestamp
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
                String timestamp = dateFormat.format(new Date());
                reportPath = FrameworkConstants.EXTENT_REPORT_FOLDER_PATH + "TestReport_" + timestamp + ".html";

                // Initialize ExtentSparkReporter
                ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);

                // Configure report
                sparkReporter.config().setDocumentTitle("Selenium Automation Test Report");
                sparkReporter.config().setReportName("Test Execution Report");
                sparkReporter.config().setTheme(Theme.DARK);
                sparkReporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");
                sparkReporter.config().setEncoding("UTF-8");

                // Initialize ExtentReports
                extentReports = new ExtentReports();
                extentReports.attachReporter(sparkReporter);

                // Set system information
                setSystemInformation();

                logger.info("ExtentReports initialized successfully. Report path: {}", reportPath);

            } catch (Exception e) {
                logger.error("Failed to initialize ExtentReports: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to initialize ExtentReports", e);
            }
        }
    }

    /**
     * Sets system information in the report
     */
    private static void setSystemInformation() {
        ConfigReader config = ConfigReader.getInstance();

        extentReports.setSystemInfo("Application", "Test Application");
        extentReports.setSystemInfo("Environment", config.getProperty("environment", "QA"));
        extentReports.setSystemInfo("Browser", config.getBrowser().toUpperCase());
        extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
        extentReports.setSystemInfo("OS Version", System.getProperty("os.version"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("User Name", System.getProperty("user.name"));
        extentReports.setSystemInfo("Base URL", config.getBaseUrl());
        extentReports.setSystemInfo("Headless Mode", String.valueOf(config.isHeadless()));
    }

    /**
     * Creates a test in the report
     *
     * @param testName Name of the test
     * @return ExtentTest instance
     */
    public static ExtentTest createTest(String testName) {
        ExtentTest test = extentReports.createTest(testName);
        extentTest.set(test);
        logger.info("Created test in report: {}", testName);
        return test;
    }

    /**
     * Creates a test with description
     *
     * @param testName Name of the test
     * @param description Test description
     * @return ExtentTest instance
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        extentTest.set(test);
        logger.info("Created test in report: {} - {}", testName, description);
        return test;
    }

    /**
     * Gets the current test instance
     *
     * @return Current ExtentTest instance
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /**
     * Logs info message in the report
     *
     * @param message Message to log
     */
    public static void logInfo(String message) {
        if (getTest() != null) {
            getTest().log(Status.INFO, message);
        }
    }

    /**
     * Logs pass message in the report
     *
     * @param message Message to log
     */
    public static void logPass(String message) {
        if (getTest() != null) {
            getTest().log(Status.PASS, MarkupHelper.createLabel(message, ExtentColor.GREEN));
        }
    }

    /**
     * Logs fail message in the report
     *
     * @param message Message to log
     */
    public static void logFail(String message) {
        if (getTest() != null) {
            getTest().log(Status.FAIL, MarkupHelper.createLabel(message, ExtentColor.RED));
        }
    }

    /**
     * Logs skip message in the report
     *
     * @param message Message to log
     */
    public static void logSkip(String message) {
        if (getTest() != null) {
            getTest().log(Status.SKIP, MarkupHelper.createLabel(message, ExtentColor.YELLOW));
        }
    }

    /**
     * Logs warning message in the report
     *
     * @param message Message to log
     */
    public static void logWarning(String message) {
        if (getTest() != null) {
            getTest().log(Status.WARNING, MarkupHelper.createLabel(message, ExtentColor.ORANGE));
        }
    }

    /**
     * Attaches screenshot to the report
     *
     * @param screenshotPath Path to screenshot file
     */
    public static void attachScreenshot(String screenshotPath) {
        try {
            if (getTest() != null && screenshotPath != null) {
                getTest().addScreenCaptureFromPath(screenshotPath);
                logger.info("Screenshot attached to report: {}", screenshotPath);
            }
        } catch (Exception e) {
            logger.error("Failed to attach screenshot to report: {}", e.getMessage(), e);
        }
    }

    /**
     * Attaches screenshot with message
     *
     * @param screenshotPath Path to screenshot file
     * @param message Message to display with screenshot
     */
    public static void attachScreenshot(String screenshotPath, String message) {
        try {
            if (getTest() != null && screenshotPath != null) {
                getTest().info(message, MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                logger.info("Screenshot with message attached to report: {}", screenshotPath);
            }
        } catch (Exception e) {
            logger.error("Failed to attach screenshot with message: {}", e.getMessage(), e);
        }
    }

    /**
     * Attaches Base64 screenshot to report
     *
     * @param base64Screenshot Base64 encoded screenshot
     * @param message Message to display with screenshot
     */
    public static void attachBase64Screenshot(String base64Screenshot, String message) {
        try {
            if (getTest() != null && base64Screenshot != null) {
                getTest().info(message, MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());
                logger.info("Base64 screenshot attached to report");
            }
        } catch (Exception e) {
            logger.error("Failed to attach Base64 screenshot: {}", e.getMessage(), e);
        }
    }

    /**
     * Assigns category to the test
     *
     * @param category Category name
     */
    public static void assignCategory(String category) {
        if (getTest() != null) {
            getTest().assignCategory(category);
        }
    }

    /**
     * Assigns multiple categories to the test
     *
     * @param categories Category names
     */
    public static void assignCategories(String... categories) {
        if (getTest() != null) {
            getTest().assignCategory(categories);
        }
    }

    /**
     * Assigns author to the test
     *
     * @param author Author name
     */
    public static void assignAuthor(String author) {
        if (getTest() != null) {
            getTest().assignAuthor(author);
        }
    }

    /**
     * Assigns device to the test
     *
     * @param device Device name
     */
    public static void assignDevice(String device) {
        if (getTest() != null) {
            getTest().assignDevice(device);
        }
    }

    /**
     * Flushes the report (writes to file)
     */
    public static void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            logger.info("ExtentReports flushed successfully");
            logger.info("Report available at: {}", reportPath);
        }
    }

    /**
     * Gets the report path
     *
     * @return Path to the report file
     */
    public static String getReportPath() {
        return reportPath;
    }

    /**
     * Creates report directory if not exists
     */
    private static void createReportDirectory() {
        try {
            File directory = new File(FrameworkConstants.EXTENT_REPORT_FOLDER_PATH);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (created) {
                    logger.info("Report directory created: {}", FrameworkConstants.EXTENT_REPORT_FOLDER_PATH);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to create report directory: {}", e.getMessage(), e);
        }
    }

    /**
     * Removes test from thread local
     */
    public static void removeTest() {
        extentTest.remove();
    }
}
