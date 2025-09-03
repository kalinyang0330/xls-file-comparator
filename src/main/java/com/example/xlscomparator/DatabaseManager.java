package com.example.xlscomparator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.List;
import java.util.Map;

/**
 * Database manager for HSQLDB operations
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    
    private Connection connection;
    private final String dbUrl;
    
    public DatabaseManager() {
        this.dbUrl = "jdbc:hsqldb:mem:xlscomparator";
    }
    
    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
    }
    
    /**
     * Establishes connection to HSQLDB
     */
    public void connect() throws SQLException {
        try {
            Class.forName("org.hsqldb.jdbcDriver");
            connection = DriverManager.getConnection(dbUrl, "SA", "");
            logger.info("Connected to HSQLDB database: {}", dbUrl);
        } catch (ClassNotFoundException e) {
            throw new SQLException("HSQLDB driver not found", e);
        }
    }
    
    /**
     * Closes the database connection
     */
    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            // Shutdown the database properly for file-based databases
            if (!dbUrl.contains(":mem:")) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("SHUTDOWN");
                }
            }
            connection.close();
            logger.info("Disconnected from database");
        }
    }
    
    /**
     * Creates a table based on the column names and data types inferred from the data
     */
    public void createTable(String tableName, List<String> columnNames, List<Map<String, Object>> sampleData) throws SQLException {
        StringBuilder createTableSQL = new StringBuilder();
        createTableSQL.append("CREATE TABLE ").append(tableName).append(" (");
        
        for (int i = 0; i < columnNames.size(); i++) {
            String columnName = sanitizeColumnName(columnNames.get(i));
            String dataType = inferDataType(columnName, sampleData);
            
            createTableSQL.append(columnName).append(" ").append(dataType);
            if (i < columnNames.size() - 1) {
                createTableSQL.append(", ");
            }
        }
        createTableSQL.append(")");
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL.toString());
            logger.info("Created table: {}", tableName);
            logger.debug("SQL: {}", createTableSQL.toString());
        }
    }
    
    /**
     * Drops a table if it exists
     */
    public void dropTableIfExists(String tableName) throws SQLException {
        String sql = "DROP TABLE IF EXISTS " + tableName;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            logger.debug("Dropped table if exists: {}", tableName);
        }
    }
    
    /**
     * Inserts data into a table
     */
    public void insertData(String tableName, List<String> columnNames, List<Map<String, Object>> data) throws SQLException {
        if (data.isEmpty()) {
            logger.warn("No data to insert into table: {}", tableName);
            return;
        }
        
        StringBuilder insertSQL = new StringBuilder();
        insertSQL.append("INSERT INTO ").append(tableName).append(" (");
        
        // Add column names
        for (int i = 0; i < columnNames.size(); i++) {
            insertSQL.append(sanitizeColumnName(columnNames.get(i)));
            if (i < columnNames.size() - 1) {
                insertSQL.append(", ");
            }
        }
        insertSQL.append(") VALUES (");
        
        // Add placeholders
        for (int i = 0; i < columnNames.size(); i++) {
            insertSQL.append("?");
            if (i < columnNames.size() - 1) {
                insertSQL.append(", ");
            }
        }
        insertSQL.append(")");
        
        try (PreparedStatement pstmt = connection.prepareStatement(insertSQL.toString())) {
            for (Map<String, Object> row : data) {
                for (int i = 0; i < columnNames.size(); i++) {
                    String columnName = columnNames.get(i);
                    Object value = row.get(columnName);
                    pstmt.setObject(i + 1, value);
                }
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            logger.info("Inserted {} rows into table: {}", results.length, tableName);
        }
    }
    
    /**
     * Executes a query and returns the results
     */
    public ResultSet executeQuery(String sql) throws SQLException {
        Statement stmt = connection.createStatement();
        return stmt.executeQuery(sql);
    }
    
    /**
     * Executes an update/insert/delete statement
     */
    public int executeUpdate(String sql) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }
    
    /**
     * Sanitizes column names to be valid SQL identifiers
     */
    private String sanitizeColumnName(String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            return "COLUMN_" + System.currentTimeMillis();
        }
        
        // Replace spaces and special characters with underscores
        String sanitized = columnName.trim()
                .replaceAll("[^a-zA-Z0-9_]", "_")
                .replaceAll("_{2,}", "_");
        
        // Ensure it starts with a letter or underscore
        if (!sanitized.matches("^[a-zA-Z_].*")) {
            sanitized = "COL_" + sanitized;
        }
        
        return sanitized.toUpperCase();
    }
    
    /**
     * Infers the SQL data type based on the sample data
     */
    private String inferDataType(String columnName, List<Map<String, Object>> sampleData) {
        if (sampleData.isEmpty()) {
            return "VARCHAR(255)";
        }
        
        // Look at the first few non-null values to infer type
        Object sampleValue = null;
        for (Map<String, Object> row : sampleData) {
            Object value = row.get(getOriginalColumnName(columnName, row));
            if (value != null) {
                sampleValue = value;
                break;
            }
        }
        
        if (sampleValue == null) {
            return "VARCHAR(255)";
        }
        
        if (sampleValue instanceof Long || sampleValue instanceof Integer) {
            return "BIGINT";
        } else if (sampleValue instanceof Double || sampleValue instanceof Float) {
            return "DOUBLE";
        } else if (sampleValue instanceof Boolean) {
            return "BOOLEAN";
        } else if (sampleValue instanceof java.util.Date) {
            return "TIMESTAMP";
        } else {
            return "VARCHAR(255)";
        }
    }
    
    /**
     * Finds the original column name from the row data
     */
    private String getOriginalColumnName(String sanitizedName, Map<String, Object> row) {
        // Try to find the original column name that matches the sanitized version
        for (String key : row.keySet()) {
            if (sanitizeColumnName(key).equals(sanitizedName)) {
                return key;
            }
        }
        return sanitizedName;
    }
    
    /**
     * Gets the database connection
     */
    public Connection getConnection() {
        return connection;
    }
    
    /**
     * Checks if the connection is valid
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}