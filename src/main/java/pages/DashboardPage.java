package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

/**
 * DashboardPage - Page Object Model for Dashboard/Home page
 * Contains all elements and actions for the dashboard page
 *
 * Features:
 * - Dashboard navigation
 * - Widget interactions
 * - User profile access
 * - Notifications management
 * - Quick actions
 *
 * @author SDET Framework Team
 * @version 1.0
 */
public class DashboardPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(DashboardPage.class);

    // Page Elements using @FindBy annotation
    @FindBy(xpath = "//h1[@class='dashboard-title' or contains(text(), 'Dashboard')]")
    private WebElement dashboardTitle;

    @FindBy(id = "user-profile-dropdown")
    private WebElement userProfileDropdown;

    @FindBy(xpath = "//a[@class='nav-link' and contains(text(), 'Profile')]")
    private WebElement profileLink;

    @FindBy(xpath = "//a[@class='nav-link' and contains(text(), 'Settings')]")
    private WebElement settingsLink;

    @FindBy(xpath = "//button[contains(text(), 'Logout')]")
    private WebElement logoutButton;

    @FindBy(id = "notifications-icon")
    private WebElement notificationsIcon;

    @FindBy(xpath = "//div[@class='notification-panel']")
    private WebElement notificationPanel;

    @FindBy(xpath = "//span[@class='notification-count']")
    private WebElement notificationCount;

    @FindBy(id = "search-box")
    private WebElement searchBox;

    @FindBy(xpath = "//button[@type='submit' and @class='search-btn']")
    private WebElement searchButton;

    @FindBy(xpath = "//div[@class='widget-container']")
    private WebElement widgetContainer;

    @FindBy(xpath = "//button[@class='add-widget-btn']")
    private WebElement addWidgetButton;

    @FindBy(xpath = "//div[@class='quick-actions']")
    private WebElement quickActionsPanel;

    @FindBy(xpath = "//a[contains(@class, 'breadcrumb-item')]")
    private WebElement breadcrumb;

    // Dynamic locators
    private final By widgetByTitle = By.xpath("//div[@class='widget' and .//h3[text()='%s']]");
    private final By menuItemByName = By.xpath("//nav//a[normalize-space()='%s']");
    private final By notificationByIndex = By.xpath("(//div[@class='notification-item'])[%d]");

    /**
     * Constructor - Initializes page elements
     *
     * @param driver WebDriver instance
     */
    public DashboardPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
        logger.info("DashboardPage initialized");
    }

    /**
     * Verifies that dashboard page is loaded
     *
     * @return true if dashboard is displayed, false otherwise
     */
    public boolean isDashboardDisplayed() {
        try {
            boolean isDisplayed = waitHelper.waitForElementToBeVisible(dashboardTitle, 10).isDisplayed();
            logger.info("Dashboard page displayed: {}", isDisplayed);
            return isDisplayed;
        } catch (Exception e) {
            logger.error("Dashboard page not displayed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets dashboard title text
     *
     * @return Dashboard title
     */
    public String getDashboardTitle() {
        try {
            String title = getText(dashboardTitle);
            logger.info("Dashboard title: {}", title);
            return title;
        } catch (Exception e) {
            logger.error("Failed to get dashboard title: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * Opens user profile dropdown
     */
    public void openUserProfileDropdown() {
        try {
            click(userProfileDropdown);
            waitHelper.waitForElementToBeVisible(profileLink, 5);
            logger.info("User profile dropdown opened");
        } catch (Exception e) {
            logger.error("Failed to open user profile dropdown: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to open user profile dropdown", e);
        }
    }

    /**
     * Clicks on Profile link
     */
    public void clickProfile() {
        try {
            openUserProfileDropdown();
            click(profileLink);
            logger.info("Clicked on Profile link");
        } catch (Exception e) {
            logger.error("Failed to click Profile link: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to click Profile link", e);
        }
    }

    /**
     * Clicks on Settings link
     */
    public void clickSettings() {
        try {
            openUserProfileDropdown();
            click(settingsLink);
            logger.info("Clicked on Settings link");
        } catch (Exception e) {
            logger.error("Failed to click Settings link: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to click Settings link", e);
        }
    }

    /**
     * Performs logout action
     */
    public void logout() {
        try {
            openUserProfileDropdown();
            click(logoutButton);
            logger.info("Logout button clicked");
        } catch (Exception e) {
            logger.error("Failed to logout: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to logout", e);
        }
    }

    /**
     * Opens notifications panel
     */
    public void openNotifications() {
        try {
            click(notificationsIcon);
            waitHelper.waitForElementToBeVisible(notificationPanel, 5);
            logger.info("Notifications panel opened");
        } catch (Exception e) {
            logger.error("Failed to open notifications: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to open notifications", e);
        }
    }

    /**
     * Gets notification count
     *
     * @return Number of notifications
     */
    public int getNotificationCount() {
        try {
            String countText = getText(notificationCount);
            int count = Integer.parseInt(countText);
            logger.info("Notification count: {}", count);
            return count;
        } catch (Exception e) {
            logger.error("Failed to get notification count: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * Searches for content
     *
     * @param searchText Text to search
     */
    public void search(String searchText) {
        try {
            sendKeys(searchBox, searchText);
            click(searchButton);
            logger.info("Searched for: {}", searchText);
        } catch (Exception e) {
            logger.error("Failed to perform search: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to perform search", e);
        }
    }

    /**
     * Checks if a widget is present by title
     *
     * @param widgetTitle Title of the widget
     * @return true if widget is present, false otherwise
     */
    public boolean isWidgetPresent(String widgetTitle) {
        try {
            By locator = By.xpath(String.format("//div[@class='widget' and .//h3[text()='%s']]", widgetTitle));
            boolean isPresent = isElementPresent(locator);
            logger.info("Widget '{}' present: {}", widgetTitle, isPresent);
            return isPresent;
        } catch (Exception e) {
            logger.error("Failed to check widget presence: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Clicks on a widget by title
     *
     * @param widgetTitle Title of the widget
     */
    public void clickWidget(String widgetTitle) {
        try {
            By locator = By.xpath(String.format("//div[@class='widget' and .//h3[text()='%s']]", widgetTitle));
            WebElement widget = driver.findElement(locator);
            click(widget);
            logger.info("Clicked on widget: {}", widgetTitle);
        } catch (Exception e) {
            logger.error("Failed to click widget: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to click widget: " + widgetTitle, e);
        }
    }

    /**
     * Navigates to a menu item
     *
     * @param menuItemName Name of the menu item
     */
    public void navigateToMenuItem(String menuItemName) {
        try {
            By locator = By.xpath(String.format("//nav//a[normalize-space()='%s']", menuItemName));
            WebElement menuItem = waitHelper.waitForElementToBeClickable(driver.findElement(locator), 10);
            click(menuItem);
            logger.info("Navigated to menu item: {}", menuItemName);
        } catch (Exception e) {
            logger.error("Failed to navigate to menu item: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to navigate to menu item: " + menuItemName, e);
        }
    }

    /**
     * Verifies user is on dashboard page
     */
    public void verifyDashboardPage() {
        try {
            Assert.assertTrue(isDashboardDisplayed(), "Dashboard page is not displayed");
            logger.info("Verified dashboard page is displayed");
        } catch (AssertionError e) {
            logger.error("Dashboard page verification failed: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Verifies expected title is displayed
     *
     * @param expectedTitle Expected dashboard title
     */
    public void verifyDashboardTitle(String expectedTitle) {
        try {
            String actualTitle = getDashboardTitle();
            Assert.assertTrue(actualTitle.contains(expectedTitle),
                    String.format("Expected title to contain '%s' but found '%s'", expectedTitle, actualTitle));
            logger.info("Dashboard title verified: {}", expectedTitle);
        } catch (AssertionError e) {
            logger.error("Dashboard title verification failed: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Verifies widget is present
     *
     * @param widgetTitle Title of the widget to verify
     */
    public void verifyWidgetPresent(String widgetTitle) {
        try {
            Assert.assertTrue(isWidgetPresent(widgetTitle),
                    String.format("Widget '%s' is not present on dashboard", widgetTitle));
            logger.info("Widget '{}' verified present", widgetTitle);
        } catch (AssertionError e) {
            logger.error("Widget verification failed: {}", e.getMessage());
            throw e;
        }
    }
}
