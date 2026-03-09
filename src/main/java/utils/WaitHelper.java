package utils;

import constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Wait Helper - Centralized wait utility for robust element synchronization
 *
 * This class provides various wait strategies to handle dynamic web elements.
 * It implements both explicit and fluent waits with proper exception handling.
 *
 * Key Features:
 * - Explicit waits for various conditions
 * - Fluent wait implementation
 * - Custom wait conditions
 * - Comprehensive error handling
 * - Detailed logging
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public class WaitHelper {

    private static final Logger logger = LogManager.getLogger(WaitHelper.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Constructor to initialize WaitHelper with WebDriver instance
     *
     * @param driver WebDriver instance
     */
    public WaitHelper(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, FrameworkConstants.EXPLICIT_WAIT);
    }

    /**
     * Waits for element to be visible
     *
     * @param locator By locator of the element
     * @return WebElement if visible
     * @throws TimeoutException if element is not visible within timeout
     */
    public WebElement waitForElementToBeVisible(By locator) {
        try {
            logger.info("Waiting for element to be visible: {}", locator);
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            logger.info("Element is now visible: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not visible within timeout: {}", locator);
            throw new TimeoutException(
                    FrameworkConstants.ELEMENT_NOT_FOUND + locator.toString(), e
            );
        }
    }

    /**
     * Waits for element to be clickable
     *
     * @param locator By locator of the element
     * @return WebElement if clickable
     * @throws TimeoutException if element is not clickable within timeout
     */
    public WebElement waitForElementToBeClickable(By locator) {
        try {
            logger.info("Waiting for element to be clickable: {}", locator);
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            logger.info("Element is now clickable: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not clickable within timeout: {}", locator);
            throw new TimeoutException(
                    FrameworkConstants.ELEMENT_NOT_CLICKABLE + locator.toString(), e
            );
        }
    }

    /**
     * Waits for element to be present in DOM
     *
     * @param locator By locator of the element
     * @return WebElement if present
     * @throws TimeoutException if element is not present within timeout
     */
    public WebElement waitForElementToBePresent(By locator) {
        try {
            logger.info("Waiting for element to be present in DOM: {}", locator);
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            logger.info("Element is now present: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not present in DOM within timeout: {}", locator);
            throw new TimeoutException(
                    FrameworkConstants.ELEMENT_NOT_FOUND + locator.toString(), e
            );
        }
    }

    /**
     * Waits for element to be invisible
     *
     * @param locator By locator of the element
     * @return true if element becomes invisible
     */
    public boolean waitForElementToBeInvisible(By locator) {
        try {
            logger.info("Waiting for element to be invisible: {}", locator);
            boolean isInvisible = wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
            logger.info("Element is now invisible: {}", locator);
            return isInvisible;
        } catch (TimeoutException e) {
            logger.warn("Element still visible after timeout: {}", locator);
            return false;
        }
    }

    /**
     * Waits for alert to be present
     *
     * @return Alert if present
     * @throws TimeoutException if alert is not present within timeout
     */
    public Alert waitForAlert() {
        try {
            logger.info("Waiting for alert to be present");
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            logger.info("Alert is now present");
            return alert;
        } catch (TimeoutException e) {
            logger.error("Alert not present within timeout");
            throw new TimeoutException("Alert not found", e);
        }
    }

    /**
     * Waits for page title to contain specific text
     *
     * @param titleText Expected title text
     * @return true if title contains the text
     * @throws TimeoutException if title doesn't contain text within timeout
     */
    public boolean waitForTitleContains(String titleText) {
        try {
            logger.info("Waiting for page title to contain: {}", titleText);
            boolean titleMatches = wait.until(ExpectedConditions.titleContains(titleText));
            logger.info("Page title now contains: {}", titleText);
            return titleMatches;
        } catch (TimeoutException e) {
            logger.error("Page title doesn't contain '{}' within timeout", titleText);
            throw new TimeoutException(
                    "Page title doesn't contain: " + titleText, e
            );
        }
    }

    /**
     * Waits for URL to contain specific text
     *
     * @param urlFragment Expected URL fragment
     * @return true if URL contains the fragment
     * @throws TimeoutException if URL doesn't contain fragment within timeout
     */
    public boolean waitForUrlContains(String urlFragment) {
        try {
            logger.info("Waiting for URL to contain: {}", urlFragment);
            boolean urlMatches = wait.until(ExpectedConditions.urlContains(urlFragment));
            logger.info("URL now contains: {}", urlFragment);
            return urlMatches;
        } catch (TimeoutException e) {
            logger.error("URL doesn't contain '{}' within timeout", urlFragment);
            throw new TimeoutException(
                    "URL doesn't contain: " + urlFragment, e
            );
        }
    }

    /**
     * Fluent Wait implementation for polling-based element detection
     *
     * @param locator By locator of the element
     * @param timeoutInSeconds Maximum wait time
     * @param pollingTimeInMillis Polling interval
     * @return WebElement if found
     */
    public WebElement fluentWait(By locator, int timeoutInSeconds, int pollingTimeInMillis) {
        logger.info("Applying fluent wait for element: {}", locator);

        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutInSeconds))
                .pollingEvery(Duration.ofMillis(pollingTimeInMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Element not found: " + locator);

        try {
            WebElement element = fluentWait.until(driver -> driver.findElement(locator));
            logger.info("Element found using fluent wait: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not found using fluent wait: {}", locator);
            throw new TimeoutException(
                    "Element not found after fluent wait: " + locator, e
            );
        }
    }

    /**
     * Waits for specific JavaScript condition to be true
     *
     * @param javaScript JavaScript code to execute
     * @return true if condition is met
     */
    public boolean waitForJavaScriptCondition(String javaScript) {
        logger.info("Waiting for JavaScript condition: {}", javaScript);

        try {
            boolean result = wait.until((ExpectedCondition<Boolean>) driver -> {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                return (Boolean) js.executeScript(javaScript);
            });
            logger.info("JavaScript condition met");
            return result;
        } catch (TimeoutException e) {
            logger.error("JavaScript condition not met within timeout");
            return false;
        }
    }

    /**
     * Waits for page to be fully loaded (document.readyState = complete)
     */
    public void waitForPageLoad() {
        logger.info("Waiting for page to load completely");

        try {
            wait.until(driver -> {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                return js.executeScript("return document.readyState").equals("complete");
            });
            logger.info("Page loaded successfully");
        } catch (TimeoutException e) {
            logger.error("Page load timeout exceeded");
            throw new TimeoutException(FrameworkConstants.PAGE_LOAD_FAILED, e);
        }
    }

    /**
     * Custom sleep method (use sparingly, prefer explicit waits)
     *
     * @param milliseconds Time to sleep in milliseconds
     */
    public void customSleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            logger.error("Sleep interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
}
