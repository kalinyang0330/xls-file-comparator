package com.example.xlscomparator.web;

import com.example.xlscomparator.ComparisonResult;
import com.example.xlscomparator.DatabaseManager;
import com.example.xlscomparator.FileComparator;
import com.example.xlscomparator.ResultFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Servlet for handling file uploads and Excel comparison
 */
@MultipartConfig(
    maxFileSize = 50 * 1024 * 1024,      // 50MB
    maxRequestSize = 100 * 1024 * 1024,   // 100MB
    fileSizeThreshold = 1024 * 1024       // 1MB
)
public class FileUploadServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(FileUploadServlet.class);
    private static final String UPLOAD_DIR = "uploads";
    private static final String REPORTS_DIR = "reports";
    
    @Override
    public void init() throws ServletException {
        super.init();
        // Create upload and reports directories
        createDirectoryIfNotExists(UPLOAD_DIR);
        createDirectoryIfNotExists(REPORTS_DIR);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String sessionId = UUID.randomUUID().toString();
        logger.info("Processing file upload request with session ID: {}", sessionId);
        
        try {
            // Get uploaded files
            Part file1Part = request.getPart("file1");
            Part file2Part = request.getPart("file2");
            String keyColumns = request.getParameter("keyColumns");
            
            if (file1Part == null || file2Part == null) {
                request.setAttribute("error", "Please select both Excel files");
                request.getRequestDispatcher("/index.jsp").forward(request, response);
                return;
            }
            
            // Validate file types
            if (!isValidExcelFile(file1Part) || !isValidExcelFile(file2Part)) {
                request.setAttribute("error", "Please upload only Excel files (.xls or .xlsx)");
                request.getRequestDispatcher("/index.jsp").forward(request, response);
                return;
            }
            
            // Save uploaded files
            String file1Path = saveUploadedFile(file1Part, sessionId + "_file1");
            String file2Path = saveUploadedFile(file2Part, sessionId + "_file2");
            
            logger.info("Files saved: {} and {}", file1Path, file2Path);
            
            // Parse key columns
            List<String> keyColumnsList = null;
            if (keyColumns != null && !keyColumns.trim().isEmpty()) {
                keyColumnsList = Arrays.asList(keyColumns.trim().split("\\s*,\\s*"));
                logger.info("Using key columns: {}", keyColumnsList);
            }
            
            // Perform comparison
            ComparisonResult result = performComparison(file1Path, file2Path, keyColumnsList);
            
            // Generate reports
            String reportPath = generateReports(result, sessionId);
            
            // Set attributes for JSP
            request.setAttribute("result", result);
            request.setAttribute("sessionId", sessionId);
            request.setAttribute("file1Name", file1Part.getSubmittedFileName());
            request.setAttribute("file2Name", file2Part.getSubmittedFileName());
            request.setAttribute("reportPath", reportPath);
            
            // Clean up uploaded files
            cleanupFile(file1Path);
            cleanupFile(file2Path);
            
            // Forward to results page
            request.getRequestDispatcher("/results.jsp").forward(request, response);
            
        } catch (Exception e) {
            logger.error("Error processing file upload", e);
            request.setAttribute("error", "Error processing files: " + e.getMessage());
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }
    
    private boolean isValidExcelFile(Part filePart) {
        String fileName = filePart.getSubmittedFileName();
        if (fileName == null) return false;
        
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.endsWith(".xls") || lowerFileName.endsWith(".xlsx");
    }
    
    private String saveUploadedFile(Part filePart, String prefix) throws IOException {
        String fileName = filePart.getSubmittedFileName();
        String extension = fileName.substring(fileName.lastIndexOf('.'));
        String savedFileName = prefix + extension;
        
        Path uploadPath = Paths.get(UPLOAD_DIR, savedFileName);
        
        try {
            Files.copy(filePart.getInputStream(), uploadPath);
            return uploadPath.toString();
        } catch (IOException e) {
            logger.error("Error saving uploaded file: {}", fileName, e);
            throw new IOException("Failed to save uploaded file: " + fileName, e);
        }
    }
    
    private ComparisonResult performComparison(String file1Path, String file2Path, List<String> keyColumns) 
            throws Exception {
        
        DatabaseManager dbManager = new DatabaseManager();
        FileComparator comparator = new FileComparator(dbManager);
        
        try {
            dbManager.connect();
            
            if (keyColumns != null && !keyColumns.isEmpty()) {
                return comparator.compareFiles(file1Path, file2Path, keyColumns);
            } else {
                return comparator.compareFiles(file1Path, file2Path);
            }
            
        } finally {
            dbManager.disconnect();
        }
    }
    
    private String generateReports(ComparisonResult result, String sessionId) throws IOException {
        String reportFileName = sessionId + "_report.txt";
        String csvFileName = sessionId + "_export.csv";
        
        Path reportPath = Paths.get(REPORTS_DIR, reportFileName);
        Path csvPath = Paths.get(REPORTS_DIR, csvFileName);
        
        // Generate detailed text report
        try (FileWriter writer = new FileWriter(reportPath.toFile())) {
            writer.write(ResultFormatter.formatDetailedReport(result));
        }
        
        // Generate CSV export
        try (FileWriter writer = new FileWriter(csvPath.toFile())) {
            writer.write(ResultFormatter.formatAsCsv(result));
        }
        
        logger.info("Reports generated: {} and {}", reportPath, csvPath);
        return sessionId;
    }
    
    private void createDirectoryIfNotExists(String dirName) {
        File dir = new File(dirName);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                logger.info("Created directory: {}", dirName);
            } else {
                logger.warn("Failed to create directory: {}", dirName);
            }
        }
    }
    
    private void cleanupFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
            logger.debug("Cleaned up file: {}", filePath);
        } catch (IOException e) {
            logger.warn("Failed to cleanup file: {}", filePath, e);
        }
    }
}