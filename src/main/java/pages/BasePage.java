package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import utils.DriverManager;
import utils.WaitHelper;

import java.util.List;

/**
 * Base Page - Parent class for all Page Object classes
 *
 * This class contains common methods that can be reused across all page objects.
 * It follows the DRY (Don't Repeat Yourself) principle and provides robust
 * element interaction methods with built-in exception handling.
 *
 * Key Features:
 * - Common element interaction methods
 * - JavaScript-based interactions as fallback
 * - Comprehensive exception handling
 * - Detailed logging
 * - Wait integration
 * - Action class integration
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public class BasePage {

    protected static final Logger logger = LogManager.getLogger(BasePage.class);
    protected WebDriver driver;
    protected WaitHelper waitHelper;
    protected Actions actions;
    protected JavascriptExecutor jsExecutor;

    /**
     * Constructor to initialize BasePage
     * Initializes WebDriver, WaitHelper, Actions, and JavascriptExecutor
     */
    public BasePage() {
        this.driver = DriverManager.getDriver();
        this.waitHelper = new WaitHelper(driver);
        this.actions = new Actions(driver);
        this.jsExecutor = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== NAVIGATION METHODS ====================

    /**
     * Navigates to specified URL
     *
     * @param url URL to navigate to
     */
    protected void navigateToUrl(String url) {
        try {
            logger.info("Navigating to URL: {}", url);
            driver.get(url);
            waitHelper.waitForPageLoad();
            logger.info("Successfully navigated to: {}", url);
        } catch (Exception e) {
            logger.error("Failed to navigate to URL: {}", url, e);
            throw new RuntimeException("Navigation failed to: " + url, e);
        }
    }

    /**
     * Gets current page URL
     *
     * @return Current URL
     */
    protected String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.info("Current URL: {}", url);
        return url;
    }

    /**
     * Gets current page title
     *
     * @return Page title
     */
    protected String getPageTitle() {
        String title = driver.getTitle();
        logger.info("Page title: {}", title);
        return title;
    }

    /**
     * Refreshes the current page
     */
    protected void refreshPage() {
        logger.info("Refreshing page");
        driver.navigate().refresh();
        waitHelper.waitForPageLoad();
    }

    // ==================== ELEMENT INTERACTION METHODS ====================

    /**
     * Clicks on element with wait and exception handling
     *
     * @param locator By locator of element to click
     */
    protected void clickElement(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBeClickable(locator);
            element.click();
            logger.info("Clicked on element: {}", locator);
        } catch (Exception e) {
            logger.warn("Standard click failed, trying JavaScript click: {}", locator);
            clickElementUsingJS(locator);
        }
    }

    /**
     * Clicks on element using JavaScript
     *
     * @param locator By locator of element to click
     */
    protected void clickElementUsingJS(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBePresent(locator);
            jsExecutor.executeScript("arguments[0].click();", element);
            logger.info("Clicked on element using JS: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to click element: {}", locator, e);
            throw new RuntimeException("Click failed on element: " + locator, e);
        }
    }

    /**
     * Enters text into input field
     *
     * @param locator By locator of input field
     * @param text Text to enter
     */
    protected void enterText(By locator, String text) {
        try {
            WebElement element = waitHelper.waitForElementToBeVisible(locator);
            element.clear();
            element.sendKeys(text);
            logger.info("Entered text '{}' into element: {}", text, locator);
        } catch (Exception e) {
            logger.error("Failed to enter text into element: {}", locator, e);
            throw new RuntimeException("Failed to enter text into: " + locator, e);
        }
    }

    /**
     * Gets text from element
     *
     * @param locator By locator of element
     * @return Element text
     */
    protected String getElementText(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBeVisible(locator);
            String text = element.getText();
            logger.info("Retrieved text '{}' from element: {}", text, locator);
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text from element: {}", locator, e);
            throw new RuntimeException("Failed to get text from: " + locator, e);
        }
    }

    /**
     * Gets attribute value from element
     *
     * @param locator By locator of element
     * @param attributeName Attribute name
     * @return Attribute value
     */
    protected String getAttributeValue(By locator, String attributeName) {
        try {
            WebElement element = waitHelper.waitForElementToBePresent(locator);
            String value = element.getAttribute(attributeName);
            logger.info("Retrieved attribute '{}' value '{}' from element: {}",
                    attributeName, value, locator);
            return value;
        } catch (Exception e) {
            logger.error("Failed to get attribute from element: {}", locator, e);
            throw new RuntimeException("Failed to get attribute from: " + locator, e);
        }
    }

    // ==================== ELEMENT STATE VERIFICATION ====================

    /**
     * Checks if element is displayed
     *
     * @param locator By locator of element
     * @return true if element is displayed
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            boolean isDisplayed = element.isDisplayed();
            logger.info("Element displayed status: {} for {}", isDisplayed, locator);
            return isDisplayed;
        } catch (NoSuchElementException e) {
            logger.info("Element not found: {}", locator);
            return false;
        }
    }

    /**
     * Checks if element is enabled
     *
     * @param locator By locator of element
     * @return true if element is enabled
     */
    protected boolean isElementEnabled(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBePresent(locator);
            boolean isEnabled = element.isEnabled();
            logger.info("Element enabled status: {} for {}", isEnabled, locator);
            return isEnabled;
        } catch (Exception e) {
            logger.error("Failed to check if element is enabled: {}", locator, e);
            return false;
        }
    }

    /**
     * Checks if element is selected (for checkboxes/radio buttons)
     *
     * @param locator By locator of element
     * @return true if element is selected
     */
    protected boolean isElementSelected(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBePresent(locator);
            boolean isSelected = element.isSelected();
            logger.info("Element selected status: {} for {}", isSelected, locator);
            return isSelected;
        } catch (Exception e) {
            logger.error("Failed to check if element is selected: {}", locator, e);
            return false;
        }
    }

    // ==================== DROPDOWN METHODS ====================

    /**
     * Selects dropdown option by visible text
     *
     * @param locator By locator of dropdown
     * @param visibleText Text to select
     */
    protected void selectDropdownByVisibleText(By locator, String visibleText) {
        try {
            WebElement element = waitHelper.waitForElementToBeVisible(locator);
            Select select = new Select(element);
            select.selectByVisibleText(visibleText);
            logger.info("Selected '{}' from dropdown: {}", visibleText, locator);
        } catch (Exception e) {
            logger.error("Failed to select dropdown option: {}", locator, e);
            throw new RuntimeException("Dropdown selection failed: " + locator, e);
        }
    }

    /**
     * Selects dropdown option by value
     *
     * @param locator By locator of dropdown
     * @param value Value to select
     */
    protected void selectDropdownByValue(By locator, String value) {
        try {
            WebElement element = waitHelper.waitForElementToBeVisible(locator);
            Select select = new Select(element);
            select.selectByValue(value);
            logger.info("Selected value '{}' from dropdown: {}", value, locator);
        } catch (Exception e) {
            logger.error("Failed to select dropdown by value: {}", locator, e);
            throw new RuntimeException("Dropdown selection failed: " + locator, e);
        }
    }

    // ==================== ACTIONS CLASS METHODS ====================

    /**
     * Hovers over element
     *
     * @param locator By locator of element
     */
    protected void hoverOverElement(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBeVisible(locator);
            actions.moveToElement(element).perform();
            logger.info("Hovered over element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to hover over element: {}", locator, e);
            throw new RuntimeException("Hover action failed: " + locator, e);
        }
    }

    /**
     * Double clicks on element
     *
     * @param locator By locator of element
     */
    protected void doubleClickElement(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBeClickable(locator);
            actions.doubleClick(element).perform();
            logger.info("Double clicked on element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to double click element: {}", locator, e);
            throw new RuntimeException("Double click failed: " + locator, e);
        }
    }

    /**
     * Right clicks on element
     *
     * @param locator By locator of element
     */
    protected void rightClickElement(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBeClickable(locator);
            actions.contextClick(element).perform();
            logger.info("Right clicked on element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to right click element: {}", locator, e);
            throw new RuntimeException("Right click failed: " + locator, e);
        }
    }

    // ==================== JAVASCRIPT EXECUTOR METHODS ====================

    /**
     * Scrolls to element using JavaScript
     *
     * @param locator By locator of element
     */
    protected void scrollToElement(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBePresent(locator);
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", element);
            logger.info("Scrolled to element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to scroll to element: {}", locator, e);
            throw new RuntimeException("Scroll failed: " + locator, e);
        }
    }

    /**
     * Highlights element (useful for debugging)
     *
     * @param locator By locator of element
     */
    protected void highlightElement(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            jsExecutor.executeScript(
                    "arguments[0].style.border='3px solid red'", element
            );
            logger.info("Highlighted element: {}", locator);
        } catch (Exception e) {
            logger.warn("Failed to highlight element: {}", locator, e);
        }
    }

    // ==================== ALERT HANDLING ====================

    /**
     * Accepts alert
     */
    protected void acceptAlert() {
        try {
            Alert alert = waitHelper.waitForAlert();
            alert.accept();
            logger.info("Alert accepted");
        } catch (Exception e) {
            logger.error("Failed to accept alert", e);
            throw new RuntimeException("Alert handling failed", e);
        }
    }

    /**
     * Dismisses alert
     */
    protected void dismissAlert() {
        try {
            Alert alert = waitHelper.waitForAlert();
            alert.dismiss();
            logger.info("Alert dismissed");
        } catch (Exception e) {
            logger.error("Failed to dismiss alert", e);
            throw new RuntimeException("Alert handling failed", e);
        }
    }

    /**
     * Gets alert text
     *
     * @return Alert text
     */
    protected String getAlertText() {
        try {
            Alert alert = waitHelper.waitForAlert();
            String alertText = alert.getText();
            logger.info("Alert text: {}", alertText);
            return alertText;
        } catch (Exception e) {
            logger.error("Failed to get alert text", e);
            throw new RuntimeException("Alert handling failed", e);
        }
    }

    // ==================== FRAME HANDLING ====================

    /**
     * Switches to frame by index
     *
     * @param frameIndex Frame index
     */
    protected void switchToFrameByIndex(int frameIndex) {
        try {
            driver.switchTo().frame(frameIndex);
            logger.info("Switched to frame by index: {}", frameIndex);
        } catch (Exception e) {
            logger.error("Failed to switch to frame by index: {}", frameIndex, e);
            throw new RuntimeException("Frame switch failed", e);
        }
    }

    /**
     * Switches to frame by name or ID
     *
     * @param nameOrId Frame name or ID
     */
    protected void switchToFrameByNameOrId(String nameOrId) {
        try {
            driver.switchTo().frame(nameOrId);
            logger.info("Switched to frame: {}", nameOrId);
        } catch (Exception e) {
            logger.error("Failed to switch to frame: {}", nameOrId, e);
            throw new RuntimeException("Frame switch failed", e);
        }
    }

    /**
     * Switches back to default content from frame
     */
    protected void switchToDefaultContent() {
        try {
            driver.switchTo().defaultContent();
            logger.info("Switched to default content");
        } catch (Exception e) {
            logger.error("Failed to switch to default content", e);
        }
    }

    // ==================== WINDOW HANDLING ====================

    /**
     * Switches to window by title
     *
     * @param windowTitle Window title
     */
    protected void switchToWindowByTitle(String windowTitle) {
        try {
            for (String handle : driver.getWindowHandles()) {
                driver.switchTo().window(handle);
                if (driver.getTitle().contains(windowTitle)) {
                    logger.info("Switched to window: {}", windowTitle);
                    return;
                }
            }
            throw new RuntimeException("Window not found: " + windowTitle);
        } catch (Exception e) {
            logger.error("Failed to switch to window: {}", windowTitle, e);
            throw new RuntimeException("Window switch failed", e);
        }
    }

    /**
     * Gets all window handles
     *
     * @return Set of window handles
     */
    protected int getNumberOfWindows() {
        int count = driver.getWindowHandles().size();
        logger.info("Number of windows: {}", count);
        return count;
    }
}
