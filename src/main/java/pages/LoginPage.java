package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

/**
 * Login Page Object Class
 *
 * This class represents the Login page and contains all elements and methods
 * specific to the login functionality.
 *
 * Page URL: https://example.com/login
 *
 * Elements:
 * - Username input field
 * - Password input field
 * - Login button
 * - Error message
 * - Forgot password link
 * - Remember me checkbox
 *
 * @author SDET Automation Team
 * @version 1.0
 * @since 2026-03-09
 */
public class LoginPage extends BasePage {

    // ==================== WEB ELEMENTS LOCATORS ====================

    // Using @FindBy annotation (PageFactory approach)
    @FindBy(id = "username")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(xpath = "//button[@type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;

    @FindBy(linkText = "Forgot Password?")
    private WebElement forgotPasswordLink;

    @FindBy(id = "remember-me")
    private WebElement rememberMeCheckbox;

    @FindBy(css = ".welcome-message")
    private WebElement welcomeMessage;

    // Alternative: Using By locators (more flexible approach)
    private final By USERNAME_INPUT = By.id("username");
    private final By PASSWORD_INPUT = By.id("password");
    private final By LOGIN_BTN = By.xpath("//button[@type='submit']");
    private final By ERROR_MSG = By.cssSelector(".error-message");
    private final By FORGOT_PASSWORD_LINK = By.linkText("Forgot Password?");
    private final By REMEMBER_ME_CHECKBOX = By.id("remember-me");
    private final By WELCOME_MSG = By.cssSelector(".welcome-message");
    private final By LOGOUT_BTN = By.id("logout");

    // ==================== CONSTRUCTOR ====================

    /**
     * Constructor to initialize LoginPage
     * Calls parent BasePage constructor
     */
    public LoginPage() {
        super();
        logger.info("LoginPage initialized");
    }

    // ==================== PAGE ACTIONS/METHODS ====================

    /**
     * Performs login with username and password
     *
     * @param username User's username
     * @param password User's password
     * @return HomePage object after successful login
     * @throws RuntimeException if login fails
     */
    public HomePage login(String username, String password) {
        try {
            logger.info("Attempting to login with username: {}", username);

            // Enter username
            enterUsername(username);

            // Enter password
            enterPassword(password);

            // Click login button
            clickLoginButton();

            // Wait for page load
            waitHelper.waitForPageLoad();

            logger.info("Login successful for user: {}", username);
            return new HomePage();

        } catch (Exception e) {
            logger.error("Login failed for user: {}", username, e);
            throw new RuntimeException("Login operation failed", e);
        }
    }

    /**
     * Performs login with remember me option
     *
     * @param username User's username
     * @param password User's password
     * @return HomePage object after successful login
     */
    public HomePage loginWithRememberMe(String username, String password) {
        try {
            logger.info("Attempting to login with remember me option");

            enterUsername(username);
            enterPassword(password);
            selectRememberMe();
            clickLoginButton();

            waitHelper.waitForPageLoad();

            logger.info("Login successful with remember me option");
            return new HomePage();

        } catch (Exception e) {
            logger.error("Login with remember me failed", e);
            throw new RuntimeException("Login operation failed", e);
        }
    }

    /**
     * Enters username into username field
     *
     * @param username Username to enter
     */
    public void enterUsername(String username) {
        try {
            logger.info("Entering username: {}", username);
            enterText(USERNAME_INPUT, username);
        } catch (Exception e) {
            logger.error("Failed to enter username", e);
            throw new RuntimeException("Failed to enter username", e);
        }
    }

    /**
     * Enters password into password field
     *
     * @param password Password to enter
     */
    public void enterPassword(String password) {
        try {
            logger.info("Entering password");
            enterText(PASSWORD_INPUT, password);
        } catch (Exception e) {
            logger.error("Failed to enter password", e);
            throw new RuntimeException("Failed to enter password", e);
        }
    }

    /**
     * Clicks the login button
     */
    public void clickLoginButton() {
        try {
            logger.info("Clicking login button");
            clickElement(LOGIN_BTN);
        } catch (Exception e) {
            logger.error("Failed to click login button", e);
            throw new RuntimeException("Failed to click login button", e);
        }
    }

    /**
     * Selects/checks the remember me checkbox
     */
    public void selectRememberMe() {
        try {
            if (!isElementSelected(REMEMBER_ME_CHECKBOX)) {
                logger.info("Selecting remember me checkbox");
                clickElement(REMEMBER_ME_CHECKBOX);
            } else {
                logger.info("Remember me checkbox already selected");
            }
        } catch (Exception e) {
            logger.error("Failed to select remember me checkbox", e);
            throw new RuntimeException("Failed to select remember me", e);
        }
    }

    /**
     * Clicks forgot password link
     *
     * @return ForgotPasswordPage object
     */
    public ForgotPasswordPage clickForgotPassword() {
        try {
            logger.info("Clicking forgot password link");
            clickElement(FORGOT_PASSWORD_LINK);
            return new ForgotPasswordPage();
        } catch (Exception e) {
            logger.error("Failed to click forgot password link", e);
            throw new RuntimeException("Failed to click forgot password", e);
        }
    }

    // ==================== VERIFICATION METHODS ====================

    /**
     * Verifies if error message is displayed
     *
     * @return true if error message is displayed
     */
    public boolean isErrorMessageDisplayed() {
        try {
            boolean isDisplayed = isElementDisplayed(ERROR_MSG);
            logger.info("Error message displayed: {}", isDisplayed);
            return isDisplayed;
        } catch (Exception e) {
            logger.warn("Error checking error message display", e);
            return false;
        }
    }

    /**
     * Gets the error message text
     *
     * @return Error message text
     */
    public String getErrorMessage() {
        try {
            String message = getElementText(ERROR_MSG);
            logger.info("Error message: {}", message);
            return message;
        } catch (Exception e) {
            logger.error("Failed to get error message", e);
            throw new RuntimeException("Failed to get error message", e);
        }
    }

    /**
     * Verifies if welcome message is displayed after login
     *
     * @return true if welcome message is displayed
     */
    public boolean isWelcomeMessageDisplayed() {
        try {
            boolean isDisplayed = isElementDisplayed(WELCOME_MSG);
            logger.info("Welcome message displayed: {}", isDisplayed);
            return isDisplayed;
        } catch (Exception e) {
            logger.warn("Error checking welcome message display", e);
            return false;
        }
    }

    /**
     * Verifies login page is loaded successfully
     *
     * @return true if login page is loaded
     */
    public boolean isLoginPageLoaded() {
        try {
            boolean isUsernameVisible = isElementDisplayed(USERNAME_INPUT);
            boolean isPasswordVisible = isElementDisplayed(PASSWORD_INPUT);
            boolean isLoginBtnVisible = isElementDisplayed(LOGIN_BTN);

            boolean isLoaded = isUsernameVisible && isPasswordVisible && isLoginBtnVisible;
            logger.info("Login page loaded: {}", isLoaded);
            return isLoaded;

        } catch (Exception e) {
            logger.error("Error checking if login page is loaded", e);
            return false;
        }
    }

    /**
     * Verifies if login button is enabled
     *
     * @return true if login button is enabled
     */
    public boolean isLoginButtonEnabled() {
        try {
            boolean isEnabled = isElementEnabled(LOGIN_BTN);
            logger.info("Login button enabled: {}", isEnabled);
            return isEnabled;
        } catch (Exception e) {
            logger.error("Failed to check if login button is enabled", e);
            return false;
        }
    }

    // ==================== ASSERTION METHODS ====================

    /**
     * Asserts that login was successful by checking URL or welcome message
     */
    public void assertLoginSuccess() {
        try {
            logger.info("Asserting login success");

            // Wait for URL to contain dashboard or home
            boolean urlCheck = waitHelper.waitForUrlContains("dashboard") ||
                    waitHelper.waitForUrlContains("home");

            Assert.assertTrue(urlCheck, "Login failed - URL doesn't contain expected path");
            logger.info("Login success assertion passed");

        } catch (AssertionError e) {
            logger.error("Login success assertion failed", e);
            throw e;
        }
    }

    /**
     * Asserts that error message is displayed with expected text
     *
     * @param expectedErrorText Expected error message text
     */
    public void assertErrorMessageDisplayed(String expectedErrorText) {
        try {
            logger.info("Asserting error message is displayed");

            Assert.assertTrue(isErrorMessageDisplayed(),
                    "Error message is not displayed");

            String actualErrorText = getErrorMessage();
            Assert.assertTrue(actualErrorText.contains(expectedErrorText),
                    "Error message doesn't match. Expected: " + expectedErrorText +
                            ", Actual: " + actualErrorText);

            logger.info("Error message assertion passed");

        } catch (AssertionError e) {
            logger.error("Error message assertion failed", e);
            throw e;
        }
    }

    /**
     * Asserts that login page is loaded and all elements are visible
     */
    public void assertLoginPageLoaded() {
        try {
            logger.info("Asserting login page is loaded");
            Assert.assertTrue(isLoginPageLoaded(),
                    "Login page is not loaded properly");
            logger.info("Login page loaded assertion passed");
        } catch (AssertionError e) {
            logger.error("Login page loaded assertion failed", e);
            throw e;
        }
    }
}

/**
 * Placeholder for ForgotPasswordPage
 * To be implemented based on application requirements
 */
class ForgotPasswordPage extends BasePage {
    public ForgotPasswordPage() {
        super();
    }
}
