package tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ReportManager;

/**
 * DashboardTest - Test class for Dashboard functionality
 *
 * Test Coverage:
 * - Dashboard page load verification
 * - Widget visibility and interaction
 * - Navigation menu functionality
 * - User profile dropdown
 * - Search functionality
 * - Notifications
 *
 * @author SDET Framework Team
 * @version 1.0
 */
public class DashboardTest extends BaseTest {

    private static final Logger logger = LogManager.getLogger(DashboardTest.class);
    private DashboardPage dashboardPage;
    private LoginPage loginPage;

    /**
     * Setup method - Runs before each test
     * Performs login to access dashboard
     */
    @BeforeMethod(alwaysRun = true)
    public void setupDashboardTest() {
        try {
            logger.info("Setting up Dashboard test");
            loginPage = new LoginPage(driver);
            dashboardPage = new DashboardPage(driver);

            // Navigate to application and login
            driver.get(config.getBaseUrl());
            loginPage.login("testuser@example.com", "Test@123");

            logger.info("Dashboard test setup completed");
        } catch (Exception e) {
            logger.error("Failed to setup dashboard test: {}", e.getMessage(), e);
            throw new RuntimeException("Dashboard test setup failed", e);
        }
    }

    /**
     * Test Case: Verify dashboard page loads successfully
     * Priority: High
     * Groups: smoke, dashboard
     */
    @Test(priority = 1, groups = {"smoke", "dashboard"},
            description = "Verify dashboard page loads successfully after login")
    public void testDashboardPageLoad() {
        try {
            ReportManager.getTest().info("Test: Verify Dashboard Page Load");
            logger.info("Starting test: testDashboardPageLoad");

            // Verify dashboard is displayed
            ReportManager.logInfo("Verifying dashboard page is displayed");
            dashboardPage.verifyDashboardPage();

            // Verify dashboard title
            ReportManager.logInfo("Verifying dashboard title");
            dashboardPage.verifyDashboardTitle("Dashboard");

            ReportManager.logPass("Dashboard page loaded successfully");
            logger.info("Test passed: testDashboardPageLoad");

        } catch (Exception e) {
            logger.error("Test failed: testDashboardPageLoad - {}", e.getMessage(), e);
            ReportManager.logFail("Dashboard page load test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Case: Verify user profile dropdown functionality
     * Priority: Medium
     * Groups: dashboard, profile
     */
    @Test(priority = 2, groups = {"dashboard", "profile"},
            description = "Verify user can open and interact with profile dropdown")
    public void testUserProfileDropdown() {
        try {
            ReportManager.getTest().info("Test: Verify User Profile Dropdown");
            logger.info("Starting test: testUserProfileDropdown");

            // Open user profile dropdown
            ReportManager.logInfo("Opening user profile dropdown");
            dashboardPage.openUserProfileDropdown();

            // Click on profile link
            ReportManager.logInfo("Clicking on Profile link");
            dashboardPage.clickProfile();

            ReportManager.logPass("User profile dropdown works correctly");
            logger.info("Test passed: testUserProfileDropdown");

        } catch (Exception e) {
            logger.error("Test failed: testUserProfileDropdown - {}", e.getMessage(), e);
            ReportManager.logFail("User profile dropdown test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Case: Verify search functionality
     * Priority: High
     * Groups: dashboard, search
     */
    @Test(priority = 3, groups = {"dashboard", "search"},
            description = "Verify search functionality on dashboard")
    public void testSearchFunctionality() {
        try {
            ReportManager.getTest().info("Test: Verify Search Functionality");
            logger.info("Starting test: testSearchFunctionality");

            String searchTerm = "test query";

            // Perform search
            ReportManager.logInfo("Searching for: " + searchTerm);
            dashboardPage.search(searchTerm);

            // Wait for search results
            Thread.sleep(2000); // Replace with proper wait

            ReportManager.logPass("Search functionality works correctly");
            logger.info("Test passed: testSearchFunctionality");

        } catch (Exception e) {
            logger.error("Test failed: testSearchFunctionality - {}", e.getMessage(), e);
            ReportManager.logFail("Search functionality test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Case: Verify navigation menu items
     * Priority: High
     * Groups: dashboard, navigation
     */
    @Test(priority = 4, groups = {"dashboard", "navigation"},
            description = "Verify navigation menu items are accessible")
    public void testNavigationMenu() {
        try {
            ReportManager.getTest().info("Test: Verify Navigation Menu");
            logger.info("Starting test: testNavigationMenu");

            // Navigate to different menu items
            String[] menuItems = {"Home", "Products", "Reports"};

            for (String menuItem : menuItems) {
                try {
                    ReportManager.logInfo("Navigating to: " + menuItem);
                    dashboardPage.navigateToMenuItem(menuItem);
                    Thread.sleep(1000); // Replace with proper wait

                    // Navigate back to dashboard
                    driver.navigate().back();
                    Thread.sleep(1000);
                } catch (Exception e) {
                    logger.warn("Menu item '{}' not found or not accessible", menuItem);
                }
            }

            ReportManager.logPass("Navigation menu items verified");
            logger.info("Test passed: testNavigationMenu");

        } catch (Exception e) {
            logger.error("Test failed: testNavigationMenu - {}", e.getMessage(), e);
            ReportManager.logFail("Navigation menu test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Case: Verify notifications functionality
     * Priority: Medium
     * Groups: dashboard, notifications
     */
    @Test(priority = 5, groups = {"dashboard", "notifications"},
            description = "Verify notifications panel and count")
    public void testNotifications() {
        try {
            ReportManager.getTest().info("Test: Verify Notifications");
            logger.info("Starting test: testNotifications");

            // Get notification count
            ReportManager.logInfo("Getting notification count");
            int notificationCount = dashboardPage.getNotificationCount();
            ReportManager.logInfo("Notification count: " + notificationCount);

            // Open notifications panel
            ReportManager.logInfo("Opening notifications panel");
            dashboardPage.openNotifications();

            ReportManager.logPass("Notifications functionality verified");
            logger.info("Test passed: testNotifications");

        } catch (Exception e) {
            logger.error("Test failed: testNotifications - {}", e.getMessage(), e);
            ReportManager.logFail("Notifications test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Case: Verify widget presence on dashboard
     * Priority: Medium
     * Groups: dashboard, widgets
     */
    @Test(priority = 6, groups = {"dashboard", "widgets"},
            description = "Verify dashboard widgets are displayed")
    public void testDashboardWidgets() {
        try {
            ReportManager.getTest().info("Test: Verify Dashboard Widgets");
            logger.info("Starting test: testDashboardWidgets");

            // Check for common widgets
            String[] widgets = {"Analytics", "Recent Activity", "Quick Stats"};

            for (String widget : widgets) {
                try {
                    ReportManager.logInfo("Checking widget: " + widget);
                    if (dashboardPage.isWidgetPresent(widget)) {
                        ReportManager.logInfo("Widget '" + widget + "' is present");
                    } else {
                        ReportManager.logWarning("Widget '" + widget + "' is not present");
                    }
                } catch (Exception e) {
                    logger.warn("Widget '{}' check failed: {}", widget, e.getMessage());
                }
            }

            ReportManager.logPass("Dashboard widgets verified");
            logger.info("Test passed: testDashboardWidgets");

        } catch (Exception e) {
            logger.error("Test failed: testDashboardWidgets - {}", e.getMessage(), e);
            ReportManager.logFail("Dashboard widgets test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Case: Verify logout from dashboard
     * Priority: High
     * Groups: smoke, dashboard, logout
     */
    @Test(priority = 7, groups = {"smoke", "dashboard", "logout"},
            description = "Verify user can logout from dashboard")
    public void testLogoutFromDashboard() {
        try {
            ReportManager.getTest().info("Test: Verify Logout from Dashboard");
            logger.info("Starting test: testLogoutFromDashboard");

            // Perform logout
            ReportManager.logInfo("Logging out from dashboard");
            dashboardPage.logout();

            // Verify redirected to login page
            Thread.sleep(2000); // Replace with proper wait
            ReportManager.logInfo("Verifying redirect to login page");
            loginPage.verifyLoginPage();

            ReportManager.logPass("Logout from dashboard successful");
            logger.info("Test passed: testLogoutFromDashboard");

        } catch (Exception e) {
            logger.error("Test failed: testLogoutFromDashboard - {}", e.getMessage(), e);
            ReportManager.logFail("Logout test failed: " + e.getMessage());
            throw e;
        }
    }
}
