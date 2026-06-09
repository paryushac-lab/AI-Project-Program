package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pages.Book;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for reading and writing Excel spreadsheets using Apache POI.
 */
public class ExcelUtils {
    private static final Logger logger = LogManager.getLogger(ExcelUtils.class);

    /**
     * Reads book data from a specified sheet in an Excel file.
     * Returns a List of List of Strings (excluding header).
     */
    public static List<List<String>> readExcelData(String filePath, String sheetName) {
        logger.info("Reading Excel data from: {} | Sheet: {}", filePath, sheetName);
        List<List<String>> data = new ArrayList<>();

        createSampleExcelIfNotExist(filePath, sheetName);

        try (FileInputStream fis = new FileInputStream(new File(filePath));
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                logger.error("Sheet '{}' not found in Excel file: {}", sheetName, filePath);
                return data;
            }

            int rowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                List<String> rowData = new ArrayList<>();
                int colCount = row.getLastCellNum();
                for (int j = 0; j < colCount; j++) {
                    Cell cell = row.getCell(j);
                    rowData.add(getCellValueAsString(cell));
                }
                data.add(rowData);
            }
            logger.info("Successfully read {} rows from sheet {}", data.size(), sheetName);
        } catch (IOException e) {
            logger.error("Error reading Excel file: ", e);
        }
        return data;
    }

    /**
     * Exports a list of Book POJOs to an Excel sheet.
     */
    public static void writeToExcel(String filePath, List<Book> books, String sheetName) {
        logger.info("Exporting {} books to Excel: {} | Sheet: {}", books.size(), filePath, sheetName);
        
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);

            // Create Header
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Book Name");
            headerRow.createCell(1).setCellValue("Price");

            // Style headers
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerRow.getCell(0).setCellStyle(headerStyle);
            headerRow.getCell(1).setCellStyle(headerStyle);

            // Populate rows
            for (int i = 0; i < books.size(); i++) {
                Book book = books.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(book.getBookName());
                row.createCell(1).setCellValue(book.getBookPrice());
            }

            // Auto-size columns
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
            logger.info("Excel data exported successfully to {}", filePath);
        } catch (IOException e) {
            logger.error("Failed to write to Excel: ", e);
        }
    }

    /**
     * Helper to get cell value as String.
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                double numericValue = cell.getNumericCellValue();
                if (numericValue == (long) numericValue) {
                    return String.format("%d", (long) numericValue);
                } else {
                    return String.format("%s", numericValue);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * Generates expected test data Excel sheet dynamically if missing.
     */
    public static synchronized void createSampleExcelIfNotExist(String filePath, String sheetName) {
        File file = new File(filePath);
        if (file.exists()) {
            return;
        }

        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        logger.info("Generating expected Excel test data file at: {}", filePath);
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("BookTitle");
            headerRow.createCell(1).setCellValue("ExpectedPrice");

            String[][] initialData = {
                {"It's Only the Himalayas", "£45.17"},
                {"Full Moon over Noah's Ark", "£49.43"},
                {"See America: A Celebration of Our National Parks & Treasured Sites", "£48.87"},
                {"Vagabonding: An Uncommon Guide to the Art of Long-Term World Travel", "£36.94"},
                {"Under the Tuscan Sun", "£37.33"},
                {"A Summer In Europe", "£44.34"},
                {"The Great Railway Bazaar", "£30.54"},
                {"A Year in Provence", "£56.88"},
                {"The Road to Little Dribbling", "£23.21"},
                {"Neither Here nor There", "£38.95"},
                {"1,000 Places to See Before You Die", "£26.08"}
            };

            for (int i = 0; i < initialData.length; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(initialData[i][0]);
                row.createCell(1).setCellValue(initialData[i][1]);
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
            logger.info("Sample Excel file generated successfully");
        } catch (IOException e) {
            logger.error("Failed to generate sample Excel: ", e);
        }
    }
}
