package constants;

import java.time.Duration;

/**
 * Framework Constants - Centralized location for all framework-level constants
 *
 * This class contains all the constant values used across the framework.
 * Using constants improves maintainability and reduces magic numbers.
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public final class FrameworkConstants {

    // Private constructor to prevent instantiation
    private FrameworkConstants() {
        throw new AssertionError("FrameworkConstants class cannot be instantiated");
    }

    // ==================== PATH CONSTANTS ====================
    public static final String PROJECT_PATH = System.getProperty("user.dir");
    public static final String CONFIG_FILE_PATH = PROJECT_PATH + "/src/main/resources/config.properties";
    public static final String SCREENSHOT_FOLDER_PATH = PROJECT_PATH + "/test-output/screenshots/";
    public static final String EXTENT_REPORT_FOLDER_PATH = PROJECT_PATH + "/test-output/reports/";
    public static final String TEST_DATA_PATH = PROJECT_PATH + "/src/test/resources/testdata/";

    // ==================== TIMEOUT CONSTANTS ====================
    public static final Duration EXPLICIT_WAIT = Duration.ofSeconds(20);
    public static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);
    public static final Duration IMPLICIT_WAIT = Duration.ofSeconds(10);
    public static final Duration SCRIPT_TIMEOUT = Duration.ofSeconds(30);

    // ==================== RETRY CONSTANTS ====================
    public static final int MAX_RETRY_COUNT = 2;
    public static final int POLLING_INTERVAL = 500; // milliseconds

    // ==================== BROWSER CONSTANTS ====================
    public static final String CHROME = "chrome";
    public static final String FIREFOX = "firefox";
    public static final String EDGE = "edge";
    public static final String SAFARI = "safari";

    // ==================== TEST DATA CONSTANTS ====================
    public static final String VALID_USERNAME = "testuser@example.com";
    public static final String VALID_PASSWORD = "Test@1234";
    public static final String INVALID_USERNAME = "invalid@example.com";
    public static final String INVALID_PASSWORD = "WrongPass123";

    // ==================== ERROR MESSAGES ====================
    public static final String ELEMENT_NOT_FOUND = "Element not found: ";
    public static final String ELEMENT_NOT_CLICKABLE = "Element is not clickable: ";
    public static final String PAGE_LOAD_FAILED = "Page failed to load: ";
    public static final String SCREENSHOT_FAILED = "Failed to capture screenshot: ";

    // ==================== SUCCESS MESSAGES ====================
    public static final String TEST_PASSED = "Test Passed Successfully";
    public static final String TEST_FAILED = "Test Failed";
    public static final String TEST_SKIPPED = "Test Skipped";

    // ==================== REPORT CONSTANTS ====================
    public static final String EXTENT_REPORT_NAME = "AutomationTestReport.html";
    public static final String REPORT_TITLE = "Selenium Automation Test Report";
    public static final String REPORT_THEME = "dark"; // dark or standard
}
