package com.example.xlscomparator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for comparing Excel files
 */
public class XlsComparatorApp {
    private static final Logger logger = LoggerFactory.getLogger(XlsComparatorApp.class);
    
    public static void main(String[] args) {
        if (args.length >= 2) {
            // Command line mode
            runCommandLineMode(args);
        } else {
            // Interactive mode
            runInteractiveMode();
        }
    }
    
    /**
     * Runs the application in command line mode
     */
    private static void runCommandLineMode(String[] args) {
        try {
            String file1 = args[0];
            String file2 = args[1];
            
            List<String> keyColumns = null;
            if (args.length > 2) {
                // Parse key columns from command line
                keyColumns = Arrays.asList(args[2].split(","));
            }
            
            ComparisonResult result = compareFiles(file1, file2, keyColumns);
            
            // Print summary to console
            System.out.println(ResultFormatter.formatSummaryReport(result));
            
            // Save detailed report to file
            String reportFile = "comparison_report.txt";
            saveReportToFile(result, reportFile);
            System.out.println("\nDetailed report saved to: " + reportFile);
            
            // Save CSV export
            String csvFile = "comparison_export.csv";
            saveCsvToFile(result, csvFile);
            System.out.println("CSV export saved to: " + csvFile);
            
        } catch (Exception e) {
            logger.error("Error in command line mode", e);
            System.err.println("Error: " + e.getMessage());
            printUsage();
            System.exit(1);
        }
    }
    
    /**
     * Runs the application in interactive mode
     */
    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in);
        
        try {
            System.out.println("=".repeat(60));
            System.out.println("EXCEL FILE COMPARATOR");
            System.out.println("=".repeat(60));
            
            // Get file paths
            System.out.print("Enter path to first Excel file: ");
            String file1 = scanner.nextLine().trim();
            
            System.out.print("Enter path to second Excel file: ");
            String file2 = scanner.nextLine().trim();
            
            // Get key columns
            System.out.print("Enter key column names (comma-separated, or press Enter to use first column): ");
            String keyColumnsInput = scanner.nextLine().trim();
            
            List<String> keyColumns = null;
            if (!keyColumnsInput.isEmpty()) {
                keyColumns = Arrays.asList(keyColumnsInput.split(","));
                // Trim whitespace from column names
                keyColumns = keyColumns.stream().map(String::trim).toList();
            }
            
            System.out.println("\nComparing files...");
            ComparisonResult result = compareFiles(file1, file2, keyColumns);
            
            // Display results
            System.out.println("\n" + ResultFormatter.formatDetailedReport(result));
            
            // Ask if user wants to save reports
            System.out.print("Save detailed report to file? (y/n): ");
            if (scanner.nextLine().trim().toLowerCase().startsWith("y")) {
                System.out.print("Enter filename (or press Enter for 'comparison_report.txt'): ");
                String filename = scanner.nextLine().trim();
                if (filename.isEmpty()) {
                    filename = "comparison_report.txt";
                }
                saveReportToFile(result, filename);
                System.out.println("Report saved to: " + filename);
            }
            
            System.out.print("Export to CSV? (y/n): ");
            if (scanner.nextLine().trim().toLowerCase().startsWith("y")) {
                System.out.print("Enter CSV filename (or press Enter for 'comparison_export.csv'): ");
                String filename = scanner.nextLine().trim();
                if (filename.isEmpty()) {
                    filename = "comparison_export.csv";
                }
                saveCsvToFile(result, filename);
                System.out.println("CSV exported to: " + filename);
            }
            
        } catch (Exception e) {
            logger.error("Error in interactive mode", e);
            System.err.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
    
    /**
     * Compares two Excel files
     */
    private static ComparisonResult compareFiles(String file1, String file2, List<String> keyColumns) throws Exception {
        DatabaseManager dbManager = new DatabaseManager();
        
        try {
            dbManager.connect();
            FileComparator comparator = new FileComparator(dbManager);
            
            if (keyColumns != null && !keyColumns.isEmpty()) {
                return comparator.compareFiles(file1, file2, keyColumns);
            } else {
                return comparator.compareFiles(file1, file2);
            }
            
        } finally {
            dbManager.disconnect();
        }
    }
    
    /**
     * Saves the detailed report to a file
     */
    private static void saveReportToFile(ComparisonResult result, String filename) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(ResultFormatter.formatDetailedReport(result));
        }
    }
    
    /**
     * Saves the CSV export to a file
     */
    private static void saveCsvToFile(ComparisonResult result, String filename) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(ResultFormatter.formatAsCsv(result));
        }
    }
    
    /**
     * Prints usage information
     */
    private static void printUsage() {
        System.out.println("\nUsage:");
        System.out.println("  java -jar xls-comparator.jar <file1> <file2> [key_columns]");
        System.out.println("  java -jar xls-comparator.jar  (for interactive mode)");
        System.out.println("\nExamples:");
        System.out.println("  java -jar xls-comparator.jar data1.xlsx data2.xlsx");
        System.out.println("  java -jar xls-comparator.jar data1.xlsx data2.xlsx \"ID,Name\"");
        System.out.println("  mvn exec:java -Dexec.args=\"data1.xlsx data2.xlsx\"");
    }
    
    /**
     * Demo method using the sample files
     */
    public static void runDemo() {
        try {
            System.out.println("Running demo with sample files...\n");
            
            String file1 = "sample-data/file1.xlsx";
            String file2 = "sample-data/file2.xlsx";
            List<String> keyColumns = Arrays.asList("ID");
            
            ComparisonResult result = compareFiles(file1, file2, keyColumns);
            System.out.println(ResultFormatter.formatDetailedReport(result));
            
        } catch (Exception e) {
            logger.error("Error running demo", e);
            System.err.println("Demo error: " + e.getMessage());
        }
    }
}