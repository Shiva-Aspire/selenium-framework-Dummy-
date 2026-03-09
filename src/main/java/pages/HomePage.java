package pages;

import org.openqa.selenium.By;
import org.testng.Assert;

/**
 * Home Page Object Class
 *
 * This class represents the Home page that appears after successful login.
 * Contains common elements and navigation methods.
 *
 * Page URL: https://example.com/home or /dashboard
 *
 * Elements:
 * - User profile icon
 * - Logout button
 * - Navigation menu
 * - Dashboard link
 * - Settings link
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public class HomePage extends BasePage {

    // ==================== WEB ELEMENTS LOCATORS ====================

    private final By USER_PROFILE_ICON = By.id("user-profile");
    private final By LOGOUT_BTN = By.id("logout");
    private final By DASHBOARD_LINK = By.linkText("Dashboard");
    private final By SETTINGS_LINK = By.linkText("Settings");
    private final By NAVIGATION_MENU = By.cssSelector(".nav-menu");
    private final By WELCOME_MESSAGE = By.cssSelector(".welcome-message");
    private final By USER_NAME_TEXT = By.cssSelector(".user-name");

    // ==================== CONSTRUCTOR ====================

    /**
     * Constructor to initialize HomePage
     */
    public HomePage() {
        super();
        logger.info("HomePage initialized");
    }

    // ==================== PAGE ACTIONS/METHODS ====================

    /**
     * Clicks on Dashboard link
     *
     * @return DashboardPage object
     */
    public DashboardPage navigateToDashboard() {
        try {
            logger.info("Navigating to Dashboard");
            clickElement(DASHBOARD_LINK);
            waitHelper.waitForPageLoad();
            return new DashboardPage();
        } catch (Exception e) {
            logger.error("Failed to navigate to Dashboard", e);
            throw new RuntimeException("Dashboard navigation failed", e);
        }
    }

    /**
     * Performs logout operation
     *
     * @return LoginPage object after logout
     */
    public LoginPage logout() {
        try {
            logger.info("Performing logout");
            clickElement(LOGOUT_BTN);
            waitHelper.waitForPageLoad();
            logger.info("Logout successful");
            return new LoginPage();
        } catch (Exception e) {
            logger.error("Logout failed", e);
            throw new RuntimeException("Logout operation failed", e);
        }
    }

    /**
     * Gets the logged-in user's name
     *
     * @return User name string
     */
    public String getUserName() {
        try {
            String userName = getElementText(USER_NAME_TEXT);
            logger.info("User name: {}", userName);
            return userName;
        } catch (Exception e) {
            logger.error("Failed to get user name", e);
            throw new RuntimeException("Failed to get user name", e);
        }
    }

    // ==================== VERIFICATION METHODS ====================

    /**
     * Verifies if home page is loaded
     *
     * @return true if home page is loaded
     */
    public boolean isHomePageLoaded() {
        try {
            boolean isLoaded = isElementDisplayed(USER_PROFILE_ICON) &&
                    isElementDisplayed(NAVIGATION_MENU);
            logger.info("Home page loaded: {}", isLoaded);
            return isLoaded;
        } catch (Exception e) {
            logger.error("Error checking if home page is loaded", e);
            return false;
        }
    }

    /**
     * Verifies if logout button is displayed
     *
     * @return true if logout button is displayed
     */
    public boolean isLogoutButtonDisplayed() {
        return isElementDisplayed(LOGOUT_BTN);
    }

    // ==================== ASSERTION METHODS ====================

    /**
     * Asserts that home page is loaded successfully
     */
    public void assertHomePageLoaded() {
        try {
            logger.info("Asserting home page is loaded");
            Assert.assertTrue(isHomePageLoaded(), "Home page is not loaded");
            logger.info("Home page loaded assertion passed");
        } catch (AssertionError e) {
            logger.error("Home page loaded assertion failed", e);
            throw e;
        }
    }
}
