package com.example.xlscomparator;

import java.util.Map;

/**
 * Formats comparison results for display
 */
public class ResultFormatter {
    
    /**
     * Formats the comparison result as a detailed text report
     */
    public static String formatDetailedReport(ComparisonResult result) {
        StringBuilder report = new StringBuilder();
        
        report.append("=".repeat(80)).append("\n");
        report.append("EXCEL FILE COMPARISON REPORT\n");
        report.append("=".repeat(80)).append("\n");
        
        report.append("File 1: ").append(result.getFile1Path()).append(" (").append(result.getTotalRowsFile1()).append(" rows)\n");
        report.append("File 2: ").append(result.getFile2Path()).append(" (").append(result.getTotalRowsFile2()).append(" rows)\n");
        report.append("\n");
        
        // Summary
        report.append("SUMMARY:\n");
        report.append("-".repeat(40)).append("\n");
        report.append("Total differences found: ").append(result.getTotalDifferences()).append("\n");
        report.append("Records only in File 1: ").append(result.getOnlyInFile1().size()).append("\n");
        report.append("Records only in File 2: ").append(result.getOnlyInFile2().size()).append("\n");
        report.append("Records with differences: ").append(result.getDifferences().size()).append("\n");
        report.append("Identical records: ").append(result.getIdentical().size()).append("\n");
        
        if (result.hasNoDifferences()) {
            report.append("\n✅ FILES ARE IDENTICAL!\n");
            return report.toString();
        }
        
        report.append("\n");
        
        // Records only in File 1
        if (!result.getOnlyInFile1().isEmpty()) {
            report.append("RECORDS ONLY IN FILE 1:\n");
            report.append("-".repeat(40)).append("\n");
            for (int i = 0; i < result.getOnlyInFile1().size(); i++) {
                report.append("Record ").append(i + 1).append(": ");
                report.append(formatRecord(result.getOnlyInFile1().get(i))).append("\n");
            }
            report.append("\n");
        }
        
        // Records only in File 2
        if (!result.getOnlyInFile2().isEmpty()) {
            report.append("RECORDS ONLY IN FILE 2:\n");
            report.append("-".repeat(40)).append("\n");
            for (int i = 0; i < result.getOnlyInFile2().size(); i++) {
                report.append("Record ").append(i + 1).append(": ");
                report.append(formatRecord(result.getOnlyInFile2().get(i))).append("\n");
            }
            report.append("\n");
        }
        
        // Records with differences
        if (!result.getDifferences().isEmpty()) {
            report.append("RECORDS WITH DIFFERENCES:\n");
            report.append("-".repeat(40)).append("\n");
            for (int i = 0; i < result.getDifferences().size(); i++) {
                ComparisonResult.DifferenceRecord diff = result.getDifferences().get(i);
                report.append("Difference ").append(i + 1).append(":\n");
                report.append("  Key: ").append(formatRecord(diff.getKeyColumns())).append("\n");
                report.append("  Different columns: ").append(diff.getDifferentColumns()).append("\n");
                
                for (String column : diff.getDifferentColumns()) {
                    Object val1 = diff.getFile1Values().get(column);
                    Object val2 = diff.getFile2Values().get(column);
                    report.append("    ").append(column).append(": ");
                    report.append("'").append(val1).append("' → '").append(val2).append("'\n");
                }
                report.append("\n");
            }
        }
        
        return report.toString();
    }
    
    /**
     * Formats the comparison result as a summary report
     */
    public static String formatSummaryReport(ComparisonResult result) {
        StringBuilder report = new StringBuilder();
        
        report.append("COMPARISON SUMMARY\n");
        report.append("=".repeat(50)).append("\n");
        report.append("File 1: ").append(result.getFile1Path()).append("\n");
        report.append("File 2: ").append(result.getFile2Path()).append("\n");
        report.append("\n");
        
        if (result.hasNoDifferences()) {
            report.append("✅ FILES ARE IDENTICAL\n");
        } else {
            report.append("❌ FILES HAVE DIFFERENCES\n");
            report.append("Total differences: ").append(result.getTotalDifferences()).append("\n");
            report.append("- Only in File 1: ").append(result.getOnlyInFile1().size()).append("\n");
            report.append("- Only in File 2: ").append(result.getOnlyInFile2().size()).append("\n");
            report.append("- Modified records: ").append(result.getDifferences().size()).append("\n");
        }
        
        return report.toString();
    }
    
    /**
     * Formats a record (map) as a readable string
     */
    private static String formatRecord(Map<String, Object> record) {
        if (record.isEmpty()) {
            return "{}";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        
        boolean first = true;
        for (Map.Entry<String, Object> entry : record.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            first = false;
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    /**
     * Formats the result as CSV for export
     */
    public static String formatAsCsv(ComparisonResult result) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("Type,File1_Value,File2_Value,Key,Column,Details\n");
        
        // Records only in File 1
        for (Map<String, Object> record : result.getOnlyInFile1()) {
            csv.append("ONLY_IN_FILE1,");
            csv.append("\"").append(formatRecord(record)).append("\",");
            csv.append(","); // No File2 value
            csv.append(","); // No specific key
            csv.append(","); // No specific column
            csv.append("Record exists only in File 1\n");
        }
        
        // Records only in File 2
        for (Map<String, Object> record : result.getOnlyInFile2()) {
            csv.append("ONLY_IN_FILE2,");
            csv.append(","); // No File1 value
            csv.append("\"").append(formatRecord(record)).append("\",");
            csv.append(","); // No specific key
            csv.append(","); // No specific column
            csv.append("Record exists only in File 2\n");
        }
        
        // Differences
        for (ComparisonResult.DifferenceRecord diff : result.getDifferences()) {
            for (String column : diff.getDifferentColumns()) {
                csv.append("DIFFERENT,");
                csv.append("\"").append(diff.getFile1Values().get(column)).append("\",");
                csv.append("\"").append(diff.getFile2Values().get(column)).append("\",");
                csv.append("\"").append(formatRecord(diff.getKeyColumns())).append("\",");
                csv.append("\"").append(column).append("\",");
                csv.append("Value differs between files\n");
            }
        }
        
        return csv.toString();
    }
}