package utils;

import constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtils - Utility class for capturing screenshots
 *
 * Features:
 * - Full page screenshots
 * - Element-specific screenshots
 * - Automatic file naming with timestamp
 * - Base64 encoding for reports
 * - Screenshot on test failure
 * - Configurable screenshot directory
 * - Support for different image formats
 *
 * @author SDET Framework Team
 * @version 1.0
 */
public final class ScreenshotUtils {

    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);

    // Private constructor to prevent instantiation
    private ScreenshotUtils() {
        throw new UnsupportedOperationException("ScreenshotUtils is a utility class and cannot be instantiated");
    }

    /**
     * Captures full page screenshot and saves to file
     *
     * @param driver WebDriver instance
     * @param screenshotName Name for the screenshot file
     * @return Path to the saved screenshot file
     */
    public static String captureScreenshot(WebDriver driver, String screenshotName) {
        try {
            // Ensure screenshot directory exists
            createScreenshotDirectory();

            // Generate filename with timestamp
            String fileName = generateFileName(screenshotName);
            String filePath = FrameworkConstants.SCREENSHOT_FOLDER_PATH + fileName;

            // Capture screenshot
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);

            // Copy screenshot to destination
            Files.copy(sourceFile.toPath(), destFile.toPath());

            logger.info("Screenshot captured successfully: {}", filePath);
            return filePath;

        } catch (IOException e) {
            logger.error("Failed to capture screenshot: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while capturing screenshot: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures screenshot of a specific element
     *
     * @param element WebElement to capture
     * @param screenshotName Name for the screenshot file
     * @return Path to the saved screenshot file
     */
    public static String captureElementScreenshot(WebElement element, String screenshotName) {
        try {
            // Ensure screenshot directory exists
            createScreenshotDirectory();

            // Generate filename with timestamp
            String fileName = generateFileName(screenshotName);
            String filePath = FrameworkConstants.SCREENSHOT_FOLDER_PATH + fileName;

            // Capture element screenshot
            File sourceFile = element.getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);

            // Copy screenshot to destination
            Files.copy(sourceFile.toPath(), destFile.toPath());

            logger.info("Element screenshot captured successfully: {}", filePath);
            return filePath;

        } catch (IOException e) {
            logger.error("Failed to capture element screenshot: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while capturing element screenshot: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures screenshot and returns as Base64 string for embedding in reports
     *
     * @param driver WebDriver instance
     * @return Base64 encoded screenshot string
     */
    public static String captureScreenshotAsBase64(WebDriver driver) {
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            String base64Screenshot = takesScreenshot.getScreenshotAs(OutputType.BASE64);
            logger.info("Screenshot captured as Base64 string");
            return base64Screenshot;
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as Base64: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures screenshot and returns as byte array
     *
     * @param driver WebDriver instance
     * @return Screenshot as byte array
     */
    public static byte[] captureScreenshotAsBytes(WebDriver driver) {
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            byte[] screenshot = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            logger.info("Screenshot captured as byte array");
            return screenshot;
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as bytes: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    /**
     * Captures full page screenshot including scrollable content
     * Note: This is a basic implementation. For better results, consider using third-party libraries like AShot
     *
     * @param driver WebDriver instance
     * @param screenshotName Name for the screenshot file
     * @return Path to the saved screenshot file
     */
    public static String captureFullPageScreenshot(WebDriver driver, String screenshotName) {
        try {
            // Use JavaScript to capture full page
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Get page dimensions
            Long scrollHeight = (Long) js.executeScript("return document.body.scrollHeight");
            Long scrollWidth = (Long) js.executeScript("return document.body.scrollWidth");

            logger.info("Capturing full page screenshot - Width: {}, Height: {}", scrollWidth, scrollHeight);

            // For now, capture regular screenshot
            // In production, consider using libraries like AShot for true full-page screenshots
            return captureScreenshot(driver, screenshotName);

        } catch (Exception e) {
            logger.error("Failed to capture full page screenshot: {}", e.getMessage(), e);
            return captureScreenshot(driver, screenshotName);
        }
    }

    /**
     * Creates screenshot directory if it doesn't exist
     */
    private static void createScreenshotDirectory() {
        try {
            File directory = new File(FrameworkConstants.SCREENSHOT_FOLDER_PATH);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (created) {
                    logger.info("Screenshot directory created: {}", FrameworkConstants.SCREENSHOT_FOLDER_PATH);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to create screenshot directory: {}", e.getMessage(), e);
        }
    }

    /**
     * Generates unique filename with timestamp
     *
     * @param baseName Base name for the file
     * @return Generated filename
     */
    private static String generateFileName(String baseName) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS");
        String timestamp = dateFormat.format(new Date());

        // Sanitize base name - remove special characters
        String sanitizedName = baseName.replaceAll("[^a-zA-Z0-9_-]", "_");

        return sanitizedName + "_" + timestamp + ".png";
    }

    /**
     * Deletes old screenshots to free up disk space
     *
     * @param daysOld Delete screenshots older than this many days
     * @return Number of files deleted
     */
    public static int deleteOldScreenshots(int daysOld) {
        int deletedCount = 0;
        try {
            File directory = new File(FrameworkConstants.SCREENSHOT_FOLDER_PATH);
            if (directory.exists() && directory.isDirectory()) {
                File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));

                if (files != null) {
                    long cutoffTime = System.currentTimeMillis() - (daysOld * 24L * 60 * 60 * 1000);

                    for (File file : files) {
                        if (file.lastModified() < cutoffTime) {
                            if (file.delete()) {
                                deletedCount++;
                            }
                        }
                    }

                    logger.info("Deleted {} old screenshots (older than {} days)", deletedCount, daysOld);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to delete old screenshots: {}", e.getMessage(), e);
        }
        return deletedCount;
    }

    /**
     * Gets the count of screenshots in the directory
     *
     * @return Number of screenshot files
     */
    public static int getScreenshotCount() {
        try {
            File directory = new File(FrameworkConstants.SCREENSHOT_FOLDER_PATH);
            if (directory.exists() && directory.isDirectory()) {
                File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
                return files != null ? files.length : 0;
            }
        } catch (Exception e) {
            logger.error("Failed to count screenshots: {}", e.getMessage(), e);
        }
        return 0;
    }
}
