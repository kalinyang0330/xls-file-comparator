package com.example.xlscomparator;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for reading XLS/XLSX files using Apache POI
 */
public class XlsReader {
    private static final Logger logger = LoggerFactory.getLogger(XlsReader.class);

    /**
     * Reads an Excel file and returns the data as a list of maps
     * Each map represents a row with column names as keys
     * 
     * @param filePath Path to the Excel file
     * @param sheetIndex Index of the sheet to read (0-based)
     * @return List of maps containing the data
     * @throws IOException if file cannot be read
     */
    public static List<Map<String, Object>> readExcelFile(String filePath, int sheetIndex) throws IOException {
        List<Map<String, Object>> data = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath)) {
            Workbook workbook = createWorkbook(filePath, fis);
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            
            // Get header row
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                logger.warn("No header row found in sheet {}", sheetIndex);
                return data;
            }
            
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValueAsString(cell));
            }
            
            // Read data rows
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;
                
                Map<String, Object> rowData = new HashMap<>();
                for (int colIndex = 0; colIndex < headers.size(); colIndex++) {
                    Cell cell = row.getCell(colIndex);
                    String columnName = headers.get(colIndex);
                    Object cellValue = getCellValue(cell);
                    rowData.put(columnName, cellValue);
                }
                data.add(rowData);
            }
            
            workbook.close();
        }
        
        logger.info("Read {} rows from file: {}", data.size(), filePath);
        return data;
    }
    
    /**
     * Creates appropriate workbook instance based on file extension
     */
    private static Workbook createWorkbook(String filePath, FileInputStream fis) throws IOException {
        if (filePath.toLowerCase().endsWith(".xlsx")) {
            return new XSSFWorkbook(fis);
        } else if (filePath.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(fis);
        } else {
            throw new IllegalArgumentException("Unsupported file format. Only .xls and .xlsx are supported.");
        }
    }
    
    /**
     * Extracts cell value as appropriate Java object
     */
    private static Object getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    double numericValue = cell.getNumericCellValue();
                    // Check if it's a whole number
                    if (numericValue == Math.floor(numericValue)) {
                        return (long) numericValue;
                    } else {
                        return numericValue;
                    }
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return evaluateFormula(cell);
            case BLANK:
                return null;
            default:
                return cell.toString();
        }
    }
    
    /**
     * Gets cell value as string for headers
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return cell.toString();
        }
    }
    
    /**
     * Evaluates formula cells
     */
    private static Object evaluateFormula(Cell cell) {
        try {
            FormulaEvaluator evaluator = cell.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator();
            CellValue cellValue = evaluator.evaluate(cell);
            
            switch (cellValue.getCellType()) {
                case STRING:
                    return cellValue.getStringValue();
                case NUMERIC:
                    double numericValue = cellValue.getNumberValue();
                    if (numericValue == Math.floor(numericValue)) {
                        return (long) numericValue;
                    } else {
                        return numericValue;
                    }
                case BOOLEAN:
                    return cellValue.getBooleanValue();
                default:
                    return cell.getCellFormula();
            }
        } catch (Exception e) {
            logger.warn("Could not evaluate formula in cell: {}", cell.getCellFormula());
            return cell.getCellFormula();
        }
    }
    
    /**
     * Gets the column names from the first row of the Excel file
     */
    public static List<String> getColumnNames(String filePath, int sheetIndex) throws IOException {
        List<String> columnNames = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath)) {
            Workbook workbook = createWorkbook(filePath, fis);
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                for (Cell cell : headerRow) {
                    columnNames.add(getCellValueAsString(cell));
                }
            }
            
            workbook.close();
        }
        
        return columnNames;
    }
}