package utils;

import constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader - Utility class for reading configuration properties
 * Implements Singleton pattern to ensure only one instance of Properties object
 *
 * Features:
 * - Loads properties from config.properties file
 * - Thread-safe singleton implementation
 * - Provides type-safe getters for different data types
 * - Handles missing properties with default values
 * - Comprehensive error handling and logging
 *
 * @author SDET Framework Team
 * @version 1.0
 */
public final class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static ConfigReader configReader;

    /**
     * Private constructor to prevent instantiation
     * Loads properties file on initialization
     */
    private ConfigReader() {
        try {
            properties = new Properties();
            FileInputStream fis = new FileInputStream(FrameworkConstants.CONFIG_FILE_PATH);
            properties.load(fis);
            fis.close();
            logger.info("Configuration file loaded successfully from: {}", FrameworkConstants.CONFIG_FILE_PATH);
        } catch (IOException e) {
            logger.error("Failed to load configuration file: {}", e.getMessage(), e);
            throw new RuntimeException("Configuration file not found at: " + FrameworkConstants.CONFIG_FILE_PATH, e);
        }
    }

    /**
     * Gets the singleton instance of ConfigReader
     * Thread-safe implementation using double-checked locking
     *
     * @return ConfigReader instance
     */
    public static ConfigReader getInstance() {
        if (configReader == null) {
            synchronized (ConfigReader.class) {
                if (configReader == null) {
                    configReader = new ConfigReader();
                }
            }
        }
        return configReader;
    }

    /**
     * Gets property value as String
     *
     * @param key Property key
     * @return Property value or null if not found
     */
    public String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Property '{}' not found in configuration file", key);
        }
        return value;
    }

    /**
     * Gets property value with default value
     *
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Property value or default value
     */
    public String getProperty(String key, String defaultValue) {
        String value = properties.getProperty(key, defaultValue);
        if (value.equals(defaultValue)) {
            logger.info("Using default value '{}' for property '{}'", defaultValue, key);
        }
        return value;
    }

    /**
     * Gets property value as Integer
     *
     * @param key Property key
     * @return Integer value or null if not found or invalid
     */
    public Integer getPropertyAsInt(String key) {
        try {
            String value = getProperty(key);
            return value != null ? Integer.parseInt(value) : null;
        } catch (NumberFormatException e) {
            logger.error("Property '{}' is not a valid integer: {}", key, e.getMessage());
            return null;
        }
    }

    /**
     * Gets property value as Integer with default value
     *
     * @param key Property key
     * @param defaultValue Default value if property not found or invalid
     * @return Integer value or default value
     */
    public int getPropertyAsInt(String key, int defaultValue) {
        try {
            String value = getProperty(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property '{}', using default: {}", key, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Gets property value as Boolean
     *
     * @param key Property key
     * @return Boolean value or false if not found
     */
    public boolean getPropertyAsBoolean(String key) {
        String value = getProperty(key);
        return value != null && Boolean.parseBoolean(value);
    }

    /**
     * Gets property value as Boolean with default value
     *
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Boolean value or default value
     */
    public boolean getPropertyAsBoolean(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    /**
     * Gets property value as Long
     *
     * @param key Property key
     * @return Long value or null if not found or invalid
     */
    public Long getPropertyAsLong(String key) {
        try {
            String value = getProperty(key);
            return value != null ? Long.parseLong(value) : null;
        } catch (NumberFormatException e) {
            logger.error("Property '{}' is not a valid long: {}", key, e.getMessage());
            return null;
        }
    }

    /**
     * Checks if a property exists
     *
     * @param key Property key
     * @return true if property exists, false otherwise
     */
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }

    /**
     * Gets all properties
     *
     * @return Properties object
     */
    public Properties getAllProperties() {
        return properties;
    }

    // Convenience methods for commonly used properties

    public String getBrowser() {
        return getProperty("browser", "chrome").toLowerCase();
    }

    public String getBaseUrl() {
        return getProperty("base.url");
    }

    public boolean isHeadless() {
        return getPropertyAsBoolean("headless", false);
    }

    public int getImplicitWait() {
        return getPropertyAsInt("implicit.wait", 10);
    }

    public int getExplicitWait() {
        return getPropertyAsInt("explicit.wait", 20);
    }

    public int getPageLoadTimeout() {
        return getPropertyAsInt("page.load.timeout", 30);
    }

    public boolean isScreenshotOnFailure() {
        return getPropertyAsBoolean("screenshot.on.failure", true);
    }

    public boolean isScreenshotOnPass() {
        return getPropertyAsBoolean("screenshot.on.pass", false);
    }

    public String getReportPath() {
        return getProperty("report.path", FrameworkConstants.EXTENT_REPORT_FOLDER_PATH);
    }
}
