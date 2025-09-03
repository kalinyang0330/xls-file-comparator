package com.example.xlscomparator;

import java.util.List;
import java.util.Map;

/**
 * Represents the result of comparing two Excel files
 */
public class ComparisonResult {
    private final String file1Path;
    private final String file2Path;
    private final int totalRowsFile1;
    private final int totalRowsFile2;
    private final List<Map<String, Object>> onlyInFile1;
    private final List<Map<String, Object>> onlyInFile2;
    private final List<DifferenceRecord> differences;
    private final List<Map<String, Object>> identical;
    
    public ComparisonResult(String file1Path, String file2Path, 
                          int totalRowsFile1, int totalRowsFile2,
                          List<Map<String, Object>> onlyInFile1,
                          List<Map<String, Object>> onlyInFile2,
                          List<DifferenceRecord> differences,
                          List<Map<String, Object>> identical) {
        this.file1Path = file1Path;
        this.file2Path = file2Path;
        this.totalRowsFile1 = totalRowsFile1;
        this.totalRowsFile2 = totalRowsFile2;
        this.onlyInFile1 = onlyInFile1;
        this.onlyInFile2 = onlyInFile2;
        this.differences = differences;
        this.identical = identical;
    }
    
    public String getFile1Path() { return file1Path; }
    public String getFile2Path() { return file2Path; }
    public int getTotalRowsFile1() { return totalRowsFile1; }
    public int getTotalRowsFile2() { return totalRowsFile2; }
    public List<Map<String, Object>> getOnlyInFile1() { return onlyInFile1; }
    public List<Map<String, Object>> getOnlyInFile2() { return onlyInFile2; }
    public List<DifferenceRecord> getDifferences() { return differences; }
    public List<Map<String, Object>> getIdentical() { return identical; }
    
    public boolean hasNoDifferences() {
        return onlyInFile1.isEmpty() && onlyInFile2.isEmpty() && differences.isEmpty();
    }
    
    public int getTotalDifferences() {
        return onlyInFile1.size() + onlyInFile2.size() + differences.size();
    }
    
    /**
     * Represents a difference between two rows that have the same key but different values
     */
    public static class DifferenceRecord {
        private final Map<String, Object> keyColumns;
        private final Map<String, Object> file1Values;
        private final Map<String, Object> file2Values;
        private final List<String> differentColumns;
        
        public DifferenceRecord(Map<String, Object> keyColumns,
                              Map<String, Object> file1Values,
                              Map<String, Object> file2Values,
                              List<String> differentColumns) {
            this.keyColumns = keyColumns;
            this.file1Values = file1Values;
            this.file2Values = file2Values;
            this.differentColumns = differentColumns;
        }
        
        public Map<String, Object> getKeyColumns() { return keyColumns; }
        public Map<String, Object> getFile1Values() { return file1Values; }
        public Map<String, Object> getFile2Values() { return file2Values; }
        public List<String> getDifferentColumns() { return differentColumns; }
    }
}