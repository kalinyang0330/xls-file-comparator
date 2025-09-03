package com.example.xlscomparator.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Servlet for downloading comparison reports
 */
public class DownloadServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(DownloadServlet.class);
    private static final String REPORTS_DIR = "reports";
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String type = request.getParameter("type");
        String sessionId = request.getParameter("session");
        
        if (type == null || sessionId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }
        
        String fileName;
        String contentType;
        String downloadName;
        
        switch (type) {
            case "report":
                fileName = sessionId + "_report.txt";
                contentType = "text/plain";
                downloadName = "comparison_report.txt";
                break;
            case "csv":
                fileName = sessionId + "_export.csv";
                contentType = "text/csv";
                downloadName = "comparison_export.csv";
                break;
            default:
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid file type");
                return;
        }
        
        Path filePath = Paths.get(REPORTS_DIR, fileName);
        File file = filePath.toFile();
        
        if (!file.exists()) {
            logger.warn("Requested file not found: {}", filePath);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        
        try {
            // Set response headers
            response.setContentType(contentType);
            response.setContentLength((int) file.length());
            response.setHeader("Content-Disposition", "attachment; filename=\"" + downloadName + "\"");
            
            // Stream file to response
            try (FileInputStream fileInputStream = new FileInputStream(file);
                 OutputStream outputStream = response.getOutputStream()) {
                
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
            
            logger.info("File downloaded: {} as {}", fileName, downloadName);
            
        } catch (IOException e) {
            logger.error("Error downloading file: {}", fileName, e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error downloading file");
        }
    }
}