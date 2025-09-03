package com.example.xlscomparator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Handles loading Excel data into HSQLDB tables
 */
public class DataLoader {
    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);
    
    private final DatabaseManager dbManager;
    
    public DataLoader(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }
    
    /**
     * Loads Excel file data into a database table
     * 
     * @param filePath Path to the Excel file
     * @param tableName Name of the table to create/populate
     * @param sheetIndex Index of the sheet to read (0-based)
     * @throws IOException if file cannot be read
     * @throws SQLException if database operations fail
     */
    public void loadExcelToTable(String filePath, String tableName, int sheetIndex) throws IOException, SQLException {
        logger.info("Loading Excel file {} into table {}", filePath, tableName);
        
        // Read Excel file
        List<Map<String, Object>> data = XlsReader.readExcelFile(filePath, sheetIndex);
        if (data.isEmpty()) {
            logger.warn("No data found in Excel file: {}", filePath);
            return;
        }
        
        // Get column names
        List<String> columnNames = XlsReader.getColumnNames(filePath, sheetIndex);
        if (columnNames.isEmpty()) {
            logger.error("No column names found in Excel file: {}", filePath);
            throw new IllegalArgumentException("Excel file must have header row with column names");
        }
        
        // Drop existing table if it exists
        dbManager.dropTableIfExists(tableName);
        
        // Create table
        dbManager.createTable(tableName, columnNames, data);
        
        // Insert data
        dbManager.insertData(tableName, columnNames, data);
        
        logger.info("Successfully loaded {} rows from {} into table {}", data.size(), filePath, tableName);
    }
    
    /**
     * Loads Excel file data into a database table with default sheet (first sheet)
     */
    public void loadExcelToTable(String filePath, String tableName) throws IOException, SQLException {
        loadExcelToTable(filePath, tableName, 0);
    }
    
    /**
     * Loads two Excel files into separate tables for comparison
     * 
     * @param file1Path Path to the first Excel file
     * @param file2Path Path to the second Excel file
     * @param table1Name Name for the first table
     * @param table2Name Name for the second table
     * @throws IOException if files cannot be read
     * @throws SQLException if database operations fail
     */
    public void loadFilesForComparison(String file1Path, String file2Path, 
                                     String table1Name, String table2Name) throws IOException, SQLException {
        logger.info("Loading files for comparison: {} -> {}, {} -> {}", 
                   file1Path, table1Name, file2Path, table2Name);
        
        // Load first file
        loadExcelToTable(file1Path, table1Name);
        
        // Load second file
        loadExcelToTable(file2Path, table2Name);
        
        logger.info("Both files loaded successfully for comparison");
    }
    
    /**
     * Gets the number of rows in a table
     */
    public int getRowCount(String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (var rs = dbManager.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    /**
     * Gets the column names from a table
     */
    public List<String> getTableColumns(String tableName) throws SQLException {
        String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = '" + tableName.toUpperCase() + "' ORDER BY ORDINAL_POSITION";
        
        java.util.List<String> columns = new java.util.ArrayList<>();
        try (var rs = dbManager.executeQuery(sql)) {
            while (rs.next()) {
                columns.add(rs.getString("COLUMN_NAME"));
            }
        }
        return columns;
    }
    
    /**
     * Validates that two tables have compatible structures for comparison
     */
    public boolean validateTablesForComparison(String table1Name, String table2Name) throws SQLException {
        List<String> columns1 = getTableColumns(table1Name);
        List<String> columns2 = getTableColumns(table2Name);
        
        if (columns1.size() != columns2.size()) {
            logger.warn("Tables have different number of columns: {} has {}, {} has {}", 
                       table1Name, columns1.size(), table2Name, columns2.size());
            return false;
        }
        
        for (int i = 0; i < columns1.size(); i++) {
            if (!columns1.get(i).equals(columns2.get(i))) {
                logger.warn("Column mismatch at position {}: {} vs {}", 
                           i, columns1.get(i), columns2.get(i));
                return false;
            }
        }
        
        logger.info("Tables {} and {} have compatible structures", table1Name, table2Name);
        return true;
    }
}