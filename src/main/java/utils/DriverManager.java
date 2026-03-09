package utils;

import constants.FrameworkConstants;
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

/**
 * Driver Manager - Singleton pattern implementation for WebDriver management
 *
 * This class manages the WebDriver instance lifecycle using ThreadLocal
 * to support parallel test execution.
 *
 * Key Features:
 * - Thread-safe WebDriver management
 * - Automatic driver setup using WebDriverManager
 * - Support for multiple browsers
 * - Configurable browser options
 * - Proper resource cleanup
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public class DriverManager {

    private static final Logger logger = LogManager.getLogger(DriverManager.class);

    // ThreadLocal to maintain separate WebDriver instance for each thread
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    // Private constructor to prevent instantiation
    private DriverManager() {
        throw new AssertionError("DriverManager class cannot be instantiated");
    }

    /**
     * Initializes WebDriver based on the specified browser type
     *
     * @param browser The browser to initialize (chrome, firefox, edge)
     * @throws IllegalArgumentException if browser type is not supported
     */
    public static void initializeDriver(String browser) {
        logger.info("Initializing WebDriver for browser: {}", browser);

        try {
            WebDriver webDriver;

            switch (browser.toLowerCase()) {
                case FrameworkConstants.CHROME:
                    webDriver = initializeChromeDriver();
                    break;

                case FrameworkConstants.FIREFOX:
                    webDriver = initializeFirefoxDriver();
                    break;

                case FrameworkConstants.EDGE:
                    webDriver = initializeEdgeDriver();
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unsupported browser: " + browser +
                                    ". Supported browsers: chrome, firefox, edge"
                    );
            }

            // Configure WebDriver timeouts
            configureDriver(webDriver);

            // Set the driver in ThreadLocal
            driver.set(webDriver);

            logger.info("WebDriver initialized successfully for: {}", browser);

        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver for browser: {}", browser, e);
            throw new RuntimeException("Driver initialization failed", e);
        }
    }

    /**
     * Initializes Chrome WebDriver with custom options
     *
     * @return Configured ChromeDriver instance
     */
    private static WebDriver initializeChromeDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-extensions");
        options.addArguments("--incognito");

        // Uncomment for headless mode
        // options.addArguments("--headless");
        // options.addArguments("--window-size=1920,1080");

        return new ChromeDriver(options);
    }

    /**
     * Initializes Firefox WebDriver with custom options
     *
     * @return Configured FirefoxDriver instance
     */
    private static WebDriver initializeFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        // Uncomment for headless mode
        // options.addArguments("--headless");

        return new FirefoxDriver(options);
    }

    /**
     * Initializes Edge WebDriver with custom options
     *
     * @return Configured EdgeDriver instance
     */
    private static WebDriver initializeEdgeDriver() {
        WebDriverManager.edgedriver().setup();

        EdgeOptions options = new EdgeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--inprivate");

        return new EdgeDriver(options);
    }

    /**
     * Configures WebDriver with standard timeouts
     *
     * @param webDriver The WebDriver instance to configure
     */
    private static void configureDriver(WebDriver webDriver) {
        webDriver.manage().timeouts().implicitlyWait(FrameworkConstants.IMPLICIT_WAIT);
        webDriver.manage().timeouts().pageLoadTimeout(FrameworkConstants.PAGE_LOAD_TIMEOUT);
        webDriver.manage().timeouts().scriptTimeout(FrameworkConstants.SCRIPT_TIMEOUT);
        webDriver.manage().window().maximize();
    }

    /**
     * Gets the WebDriver instance for the current thread
     *
     * @return WebDriver instance
     * @throws IllegalStateException if driver is not initialized
     */
    public static WebDriver getDriver() {
        WebDriver webDriver = driver.get();

        if (webDriver == null) {
            logger.error("WebDriver is not initialized. Call initializeDriver() first.");
            throw new IllegalStateException(
                    "WebDriver not initialized. Please initialize the driver before accessing it."
            );
        }

        return webDriver;
    }

    /**
     * Quits the WebDriver and removes it from ThreadLocal
     * Ensures proper resource cleanup
     */
    public static void quitDriver() {
        WebDriver webDriver = driver.get();

        if (webDriver != null) {
            try {
                logger.info("Quitting WebDriver...");
                webDriver.quit();
                logger.info("WebDriver quit successfully");
            } catch (Exception e) {
                logger.error("Error while quitting WebDriver", e);
            } finally {
                driver.remove();
            }
        }
    }
}
