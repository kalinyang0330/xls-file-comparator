<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>XLS File Comparator</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>📊 XLS File Comparator</h1>
            <p>Compare two Excel files using SQL-powered analysis</p>
        </div>

        <div class="upload-card">
            <c:if test="${not empty error}">
                <div class="error-message">
                    <strong>Error:</strong> ${error}
                </div>
            </c:if>

            <c:if test="${not empty success}">
                <div class="success-message">
                    <strong>Success:</strong> ${success}
                </div>
            </c:if>

            <form action="upload" method="post" enctype="multipart/form-data" class="upload-form" id="uploadForm">
                <div class="file-input-group">
                    <label for="file1">📄 First Excel File:</label>
                    <div class="file-input">
                        <input type="file" id="file1" name="file1" accept=".xls,.xlsx" required>
                    </div>
                </div>

                <div class="file-input-group">
                    <label for="file2">📄 Second Excel File:</label>
                    <div class="file-input">
                        <input type="file" id="file2" name="file2" accept=".xls,.xlsx" required>
                    </div>
                </div>

                <div class="key-columns-group">
                    <label for="keyColumns">🔑 Key Columns (Optional):</label>
                    <input type="text" id="keyColumns" name="keyColumns" 
                           placeholder="e.g., ID or ID,Name or leave empty for first column">
                    <small>Specify which columns to use as primary keys for comparison. Leave empty to use the first column.</small>
                </div>

                <button type="submit" class="submit-btn" id="submitBtn">
                    🔍 Compare Files
                </button>
            </form>
        </div>

        <div class="upload-card" style="margin-top: 30px;">
            <h3>📋 How to Use</h3>
            <ol>
                <li><strong>Select Files:</strong> Choose two Excel files (.xls or .xlsx) to compare</li>
                <li><strong>Key Columns:</strong> Optionally specify which columns to use as primary keys (e.g., "ID" or "ID,Name")</li>
                <li><strong>Compare:</strong> Click the compare button to analyze differences</li>
                <li><strong>Results:</strong> View detailed comparison results and download reports</li>
            </ol>
            
            <h4>🎯 Features</h4>
            <ul>
                <li>SQL-powered comparison using HSQLDB</li>
                <li>Identifies records only in first file</li>
                <li>Identifies records only in second file</li>
                <li>Shows detailed field-by-field differences</li>
                <li>Generates downloadable reports (TXT and CSV)</li>
                <li>Supports large Excel files</li>
            </ul>
        </div>
    </div>

    <script>
        document.getElementById('uploadForm').addEventListener('submit', function(e) {
            const submitBtn = document.getElementById('submitBtn');
            const file1 = document.getElementById('file1').files[0];
            const file2 = document.getElementById('file2').files[0];
            
            if (!file1 || !file2) {
                alert('Please select both Excel files');
                e.preventDefault();
                return;
            }
            
            // Show loading state
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<div class="spinner" style="width: 20px; height: 20px; display: inline-block; margin-right: 10px;"></div>Processing...';
        });

        // File input styling
        document.querySelectorAll('input[type="file"]').forEach(input => {
            input.addEventListener('change', function(e) {
                const fileName = e.target.files[0]?.name || 'No file selected';
                const fileInput = e.target.closest('.file-input');
                
                // Update visual feedback
                if (e.target.files[0]) {
                    fileInput.style.borderColor = '#48bb78';
                    fileInput.style.background = '#f0fff4';
                } else {
                    fileInput.style.borderColor = '#ddd';
                    fileInput.style.background = '#f9f9f9';
                }
            });
        });
    </script>
</body>
</html>