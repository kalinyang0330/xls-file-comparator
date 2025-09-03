package com.example.xlscomparator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

/**
 * Compares two Excel files using SQL queries on HSQLDB
 */
public class FileComparator {
    private static final Logger logger = LoggerFactory.getLogger(FileComparator.class);
    
    private final DatabaseManager dbManager;
    private final DataLoader dataLoader;
    
    public FileComparator(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.dataLoader = new DataLoader(dbManager);
    }
    
    /**
     * Compares two Excel files and returns detailed comparison results
     * 
     * @param file1Path Path to the first Excel file
     * @param file2Path Path to the second Excel file
     * @param keyColumns List of column names to use as primary key for comparison
     * @return ComparisonResult containing all differences
     */
    public ComparisonResult compareFiles(String file1Path, String file2Path, List<String> keyColumns) 
            throws Exception {
        logger.info("Comparing files: {} vs {}", file1Path, file2Path);
        
        String table1 = "FILE1_DATA";
        String table2 = "FILE2_DATA";
        
        // Load both files into database
        dataLoader.loadFilesForComparison(file1Path, file2Path, table1, table2);
        
        // Validate table structures
        if (!dataLoader.validateTablesForComparison(table1, table2)) {
            throw new IllegalArgumentException("Files have incompatible structures for comparison");
        }
        
        // Get row counts
        int totalRowsFile1 = dataLoader.getRowCount(table1);
        int totalRowsFile2 = dataLoader.getRowCount(table2);
        
        // Sanitize key column names for SQL
        List<String> sanitizedKeyColumns = new ArrayList<>();
        for (String keyCol : keyColumns) {
            sanitizedKeyColumns.add(sanitizeColumnName(keyCol));
        }
        
        // Find records only in file1
        List<Map<String, Object>> onlyInFile1 = findRecordsOnlyInTable(table1, table2, sanitizedKeyColumns);
        
        // Find records only in file2
        List<Map<String, Object>> onlyInFile2 = findRecordsOnlyInTable(table2, table1, sanitizedKeyColumns);
        
        // Find records with differences
        List<ComparisonResult.DifferenceRecord> differences = findDifferences(table1, table2, sanitizedKeyColumns);
        
        // Find identical records
        List<Map<String, Object>> identical = findIdenticalRecords(table1, table2, sanitizedKeyColumns);
        
        ComparisonResult result = new ComparisonResult(
            file1Path, file2Path, totalRowsFile1, totalRowsFile2,
            onlyInFile1, onlyInFile2, differences, identical
        );
        
        logger.info("Comparison completed. Total differences: {}", result.getTotalDifferences());
        return result;
    }
    
    /**
     * Compares files using the first column as the key
     */
    public ComparisonResult compareFiles(String file1Path, String file2Path) throws Exception {
        // Load first file to get column names
        String table1 = "FILE1_DATA";
        dataLoader.loadExcelToTable(file1Path, table1);
        
        List<String> columns = dataLoader.getTableColumns(table1);
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("No columns found in the first file");
        }
        
        // Use the first column as the key
        List<String> keyColumns = Arrays.asList(columns.get(0));
        
        return compareFiles(file1Path, file2Path, keyColumns);
    }
    
    /**
     * Finds records that exist only in the first table
     */
    private List<Map<String, Object>> findRecordsOnlyInTable(String table1, String table2, List<String> keyColumns) 
            throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT t1.* FROM ").append(table1).append(" t1 ");
        sql.append("LEFT JOIN ").append(table2).append(" t2 ON ");
        
        for (int i = 0; i < keyColumns.size(); i++) {
            if (i > 0) sql.append(" AND ");
            sql.append("t1.").append(keyColumns.get(i)).append(" = t2.").append(keyColumns.get(i));
        }
        
        sql.append(" WHERE ");
        for (int i = 0; i < keyColumns.size(); i++) {
            if (i > 0) sql.append(" AND ");
            sql.append("t2.").append(keyColumns.get(i)).append(" IS NULL");
        }
        
        return executeQueryToList(sql.toString());
    }
    
    /**
     * Finds records that have the same key but different values
     */
    private List<ComparisonResult.DifferenceRecord> findDifferences(String table1, String table2, List<String> keyColumns) 
            throws SQLException {
        List<String> allColumns = dataLoader.getTableColumns(table1);
        List<String> valueColumns = new ArrayList<>(allColumns);
        valueColumns.removeAll(keyColumns);
        
        if (valueColumns.isEmpty()) {
            return new ArrayList<>(); // No value columns to compare
        }
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        
        // Select key columns
        for (String keyCol : keyColumns) {
            sql.append("t1.").append(keyCol).append(", ");
        }
        
        // Select all columns from both tables for comparison
        for (String col : allColumns) {
            sql.append("t1.").append(col).append(" as t1_").append(col).append(", ");
            sql.append("t2.").append(col).append(" as t2_").append(col);
            if (!col.equals(allColumns.get(allColumns.size() - 1))) {
                sql.append(", ");
            }
        }
        
        sql.append(" FROM ").append(table1).append(" t1 ");
        sql.append("INNER JOIN ").append(table2).append(" t2 ON ");
        
        for (int i = 0; i < keyColumns.size(); i++) {
            if (i > 0) sql.append(" AND ");
            sql.append("t1.").append(keyColumns.get(i)).append(" = t2.").append(keyColumns.get(i));
        }
        
        sql.append(" WHERE ");
        for (int i = 0; i < valueColumns.size(); i++) {
            if (i > 0) sql.append(" OR ");
            sql.append("(t1.").append(valueColumns.get(i)).append(" != t2.").append(valueColumns.get(i));
            sql.append(" OR (t1.").append(valueColumns.get(i)).append(" IS NULL AND t2.").append(valueColumns.get(i)).append(" IS NOT NULL)");
            sql.append(" OR (t1.").append(valueColumns.get(i)).append(" IS NOT NULL AND t2.").append(valueColumns.get(i)).append(" IS NULL))");
        }
        
        List<ComparisonResult.DifferenceRecord> differences = new ArrayList<>();
        
        try (ResultSet rs = dbManager.executeQuery(sql.toString())) {
            while (rs.next()) {
                Map<String, Object> keyValues = new HashMap<>();
                Map<String, Object> file1Values = new HashMap<>();
                Map<String, Object> file2Values = new HashMap<>();
                List<String> differentColumns = new ArrayList<>();
                
                // Extract key values
                for (String keyCol : keyColumns) {
                    keyValues.put(keyCol, rs.getObject(keyCol));
                }
                
                // Extract and compare all column values
                for (String col : allColumns) {
                    Object val1 = rs.getObject("t1_" + col);
                    Object val2 = rs.getObject("t2_" + col);
                    
                    file1Values.put(col, val1);
                    file2Values.put(col, val2);
                    
                    if (!Objects.equals(val1, val2)) {
                        differentColumns.add(col);
                    }
                }
                
                differences.add(new ComparisonResult.DifferenceRecord(
                    keyValues, file1Values, file2Values, differentColumns
                ));
            }
        }
        
        return differences;
    }
    
    /**
     * Finds records that are identical in both tables
     */
    private List<Map<String, Object>> findIdenticalRecords(String table1, String table2, List<String> keyColumns) 
            throws SQLException {
        List<String> allColumns = dataLoader.getTableColumns(table1);
        List<String> valueColumns = new ArrayList<>(allColumns);
        valueColumns.removeAll(keyColumns);
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT t1.* FROM ").append(table1).append(" t1 ");
        sql.append("INNER JOIN ").append(table2).append(" t2 ON ");
        
        for (int i = 0; i < keyColumns.size(); i++) {
            if (i > 0) sql.append(" AND ");
            sql.append("t1.").append(keyColumns.get(i)).append(" = t2.").append(keyColumns.get(i));
        }
        
        if (!valueColumns.isEmpty()) {
            sql.append(" WHERE ");
            for (int i = 0; i < valueColumns.size(); i++) {
                if (i > 0) sql.append(" AND ");
                sql.append("(t1.").append(valueColumns.get(i)).append(" = t2.").append(valueColumns.get(i));
                sql.append(" OR (t1.").append(valueColumns.get(i)).append(" IS NULL AND t2.").append(valueColumns.get(i)).append(" IS NULL))");
            }
        }
        
        return executeQueryToList(sql.toString());
    }
    
    /**
     * Executes a query and returns results as a list of maps
     */
    private List<Map<String, Object>> executeQueryToList(String sql) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try (ResultSet rs = dbManager.executeQuery(sql)) {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                results.add(row);
            }
        }
        
        return results;
    }
    
    /**
     * Sanitizes column names for SQL usage
     */
    private String sanitizeColumnName(String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            return "COLUMN_" + System.currentTimeMillis();
        }
        
        return columnName.trim()
                .replaceAll("[^a-zA-Z0-9_]", "_")
                .replaceAll("_{2,}", "_")
                .toUpperCase();
    }
}