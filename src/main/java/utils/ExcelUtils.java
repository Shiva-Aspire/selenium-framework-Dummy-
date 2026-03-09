package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * ExcelUtils - Utility class for reading and writing Excel files
 * Supports data-driven testing with Excel as data source
 *
 * Features:
 * - Read data from Excel sheets
 * - Write data to Excel sheets
 * - Support for multiple data types
 * - Row and column operations
 * - Cell styling and formatting
 * - Data providers for TestNG
 *
 * @author SDET Framework Team
 * @version 1.0
 */
public final class ExcelUtils {

    private static final Logger logger = LogManager.getLogger(ExcelUtils.class);

    // Private constructor to prevent instantiation
    private ExcelUtils() {
        throw new UnsupportedOperationException("ExcelUtils is a utility class and cannot be instantiated");
    }

    /**
     * Reads all data from an Excel sheet
     *
     * @param filePath Path to Excel file
     * @param sheetName Name of the sheet
     * @return 2D array of data
     */
    public static Object[][] readExcelData(String filePath, String sheetName) {
        Object[][] data = null;
        Workbook workbook = null;
        FileInputStream fis = null;

        try {
            fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, filePath);
                return new Object[0][0];
            }

            int rowCount = sheet.getLastRowNum();
            int colCount = sheet.getRow(0).getLastCellNum();

            data = new Object[rowCount][colCount];

            for (int i = 0; i < rowCount; i++) {
                Row row = sheet.getRow(i + 1); // Skip header row
                for (int j = 0; j < colCount; j++) {
                    Cell cell = row.getCell(j);
                    data[i][j] = getCellValue(cell);
                }
            }

            logger.info("Successfully read {} rows and {} columns from sheet '{}'", rowCount, colCount, sheetName);

        } catch (IOException e) {
            logger.error("Failed to read Excel file: {}", e.getMessage(), e);
        } finally {
            closeResources(workbook, fis);
        }

        return data;
    }

    /**
     * Reads data from Excel as List of Maps (each map represents a row)
     *
     * @param filePath Path to Excel file
     * @param sheetName Name of the sheet
     * @return List of Maps with column headers as keys
     */
    public static List<Map<String, String>> readExcelDataAsListOfMaps(String filePath, String sheetName) {
        List<Map<String, String>> dataList = new ArrayList<>();
        Workbook workbook = null;
        FileInputStream fis = null;

        try {
            fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                logger.error("Sheet '{}' not found in file: {}", sheetName, filePath);
                return dataList;
            }

            // Get header row
            Row headerRow = sheet.getRow(0);
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValue(cell).toString());
            }

            // Read data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Map<String, String> rowData = new HashMap<>();
                    for (int j = 0; j < headers.size(); j++) {
                        Cell cell = row.getCell(j);
                        String value = cell != null ? getCellValue(cell).toString() : "";
                        rowData.put(headers.get(j), value);
                    }
                    dataList.add(rowData);
                }
            }

            logger.info("Successfully read {} rows from sheet '{}'", dataList.size(), sheetName);

        } catch (IOException e) {
            logger.error("Failed to read Excel file: {}", e.getMessage(), e);
        } finally {
            closeResources(workbook, fis);
        }

        return dataList;
    }

    /**
     * Reads a specific cell value
     *
     * @param filePath Path to Excel file
     * @param sheetName Name of the sheet
     * @param rowNum Row number (0-based)
     * @param colNum Column number (0-based)
     * @return Cell value as String
     */
    public static String getCellData(String filePath, String sheetName, int rowNum, int colNum) {
        Workbook workbook = null;
        FileInputStream fis = null;
        String cellValue = "";

        try {
            fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet != null) {
                Row row = sheet.getRow(rowNum);
                if (row != null) {
                    Cell cell = row.getCell(colNum);
                    cellValue = getCellValue(cell).toString();
                }
            }

        } catch (IOException e) {
            logger.error("Failed to read cell data: {}", e.getMessage(), e);
        } finally {
            closeResources(workbook, fis);
        }

        return cellValue;
    }

    /**
     * Writes data to a specific cell
     *
     * @param filePath Path to Excel file
     * @param sheetName Name of the sheet
     * @param rowNum Row number (0-based)
     * @param colNum Column number (0-based)
     * @param data Data to write
     * @return true if successful, false otherwise
     */
    public static boolean setCellData(String filePath, String sheetName, int rowNum, int colNum, String data) {
        Workbook workbook = null;
        FileInputStream fis = null;
        FileOutputStream fos = null;

        try {
            fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                sheet = workbook.createSheet(sheetName);
            }

            Row row = sheet.getRow(rowNum);
            if (row == null) {
                row = sheet.createRow(rowNum);
            }

            Cell cell = row.getCell(colNum);
            if (cell == null) {
                cell = row.createCell(colNum);
            }

            cell.setCellValue(data);

            fos = new FileOutputStream(filePath);
            workbook.write(fos);

            logger.info("Data written successfully to cell [{},{}] in sheet '{}'", rowNum, colNum, sheetName);
            return true;

        } catch (IOException e) {
            logger.error("Failed to write cell data: {}", e.getMessage(), e);
            return false;
        } finally {
            closeResources(workbook, fis, fos);
        }
    }

    /**
     * Gets the row count (excluding header)
     *
     * @param filePath Path to Excel file
     * @param sheetName Name of the sheet
     * @return Number of rows
     */
    public static int getRowCount(String filePath, String sheetName) {
        Workbook workbook = null;
        FileInputStream fis = null;
        int rowCount = 0;

        try {
            fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet != null) {
                rowCount = sheet.getLastRowNum();
            }

        } catch (IOException e) {
            logger.error("Failed to get row count: {}", e.getMessage(), e);
        } finally {
            closeResources(workbook, fis);
        }

        return rowCount;
    }

    /**
     * Gets the column count
     *
     * @param filePath Path to Excel file
     * @param sheetName Name of the sheet
     * @return Number of columns
     */
    public static int getColumnCount(String filePath, String sheetName) {
        Workbook workbook = null;
        FileInputStream fis = null;
        int colCount = 0;

        try {
            fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet != null && sheet.getRow(0) != null) {
                colCount = sheet.getRow(0).getLastCellNum();
            }

        } catch (IOException e) {
            logger.error("Failed to get column count: {}", e.getMessage(), e);
        } finally {
            closeResources(workbook, fis);
        }

        return colCount;
    }

    /**
     * Gets cell value based on cell type
     *
     * @param cell Excel cell
     * @return Cell value as Object
     */
    private static Object getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                    return dateFormat.format(cell.getDateCellValue());
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    /**
     * Closes workbook and file streams
     */
    private static void closeResources(Workbook workbook, FileInputStream fis) {
        try {
            if (workbook != null) {
                workbook.close();
            }
            if (fis != null) {
                fis.close();
            }
        } catch (IOException e) {
            logger.error("Failed to close resources: {}", e.getMessage(), e);
        }
    }

    /**
     * Closes workbook and file streams (with output stream)
     */
    private static void closeResources(Workbook workbook, FileInputStream fis, FileOutputStream fos) {
        try {
            if (workbook != null) {
                workbook.close();
            }
            if (fis != null) {
                fis.close();
            }
            if (fos != null) {
                fos.close();
            }
        } catch (IOException e) {
            logger.error("Failed to close resources: {}", e.getMessage(), e);
        }
    }
}
