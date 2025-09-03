<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Comparison Results - XLS File Comparator</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>📊 Comparison Results</h1>
            <p>Analysis complete - Review the differences below</p>
        </div>

        <div class="results-card">
            <div class="results-header">
                <h2>📋 Comparison Summary</h2>
                <p><strong>File 1:</strong> ${file1Name}</p>
                <p><strong>File 2:</strong> ${file2Name}</p>
            </div>

            <div class="summary-stats">
                <div class="stat-card">
                    <h3>${result.totalDifferences}</h3>
                    <p>Total Differences</p>
                </div>
                <div class="stat-card">
                    <h3>${fn:length(result.onlyInFile1)}</h3>
                    <p>Only in File 1</p>
                </div>
                <div class="stat-card">
                    <h3>${fn:length(result.onlyInFile2)}</h3>
                    <p>Only in File 2</p>
                </div>
                <div class="stat-card">
                    <h3>${fn:length(result.differences)}</h3>
                    <p>Modified Records</p>
                </div>
            </div>

            <c:if test="${result.totalDifferences == 0}">
                <div class="success-message">
                    <h3>✅ Files are identical!</h3>
                    <p>No differences were found between the two Excel files.</p>
                </div>
            </c:if>

            <c:if test="${result.totalDifferences > 0}">
                <!-- Records only in File 1 -->
                <c:if test="${not empty result.onlyInFile1}">
                    <div class="differences-section">
                        <h3>📄 Records Only in File 1 (${fn:length(result.onlyInFile1)} records)</h3>
                        <c:forEach var="record" items="${result.onlyInFile1}" varStatus="status">
                            <div class="only-in-file file1">
                                <div class="difference-key">Record ${status.index + 1}:</div>
                                <div class="record-data">
                                    <c:forEach var="entry" items="${record}">
                                        <strong>${entry.key}:</strong> ${entry.value}<br>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>

                <!-- Records only in File 2 -->
                <c:if test="${not empty result.onlyInFile2}">
                    <div class="differences-section">
                        <h3>📄 Records Only in File 2 (${fn:length(result.onlyInFile2)} records)</h3>
                        <c:forEach var="record" items="${result.onlyInFile2}" varStatus="status">
                            <div class="only-in-file file2">
                                <div class="difference-key">Record ${status.index + 1}:</div>
                                <div class="record-data">
                                    <c:forEach var="entry" items="${record}">
                                        <strong>${entry.key}:</strong> ${entry.value}<br>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>

                <!-- Records with differences -->
                <c:if test="${not empty result.differences}">
                    <div class="differences-section">
                        <h3>🔄 Records with Differences (${fn:length(result.differences)} records)</h3>
                        <c:forEach var="diff" items="${result.differences}" varStatus="status">
                            <div class="difference-item">
                                <div class="difference-key">
                                    Difference ${status.index + 1} - Key: 
                                    <c:forEach var="keyEntry" items="${diff.keyColumns}" varStatus="keyStatus">
                                        ${keyEntry.key}=${keyEntry.value}<c:if test="${!keyStatus.last}">, </c:if>
                                    </c:forEach>
                                </div>
                                <div class="difference-changes">
                                    <c:forEach var="column" items="${diff.differentColumns}">
                                        <div class="change-item">
                                            <span class="change-field">${column}:</span>
                                            <span class="change-values">
                                                <span class="old-value">${diff.file1Values[column]}</span>
                                                →
                                                <span class="new-value">${diff.file2Values[column]}</span>
                                            </span>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>
            </c:if>

            <!-- Download links -->
            <div class="download-links">
                <h3>📥 Download Reports</h3>
                <a href="download?type=report&session=${sessionId}" class="download-btn">
                    📄 Download Detailed Report (TXT)
                </a>
                <a href="download?type=csv&session=${sessionId}" class="download-btn">
                    📊 Download CSV Export
                </a>
            </div>

            <!-- Back to upload -->
            <div style="text-align: center; margin-top: 30px;">
                <a href="index.jsp" class="submit-btn" style="display: inline-block; text-decoration: none;">
                    🔄 Compare More Files
                </a>
            </div>
        </div>
    </div>

    <script>
        // Auto-scroll to results
        window.addEventListener('load', function() {
            document.querySelector('.results-card').scrollIntoView({ 
                behavior: 'smooth', 
                block: 'start' 
            });
        });

        // Add click-to-copy functionality for record data
        document.querySelectorAll('.record-data').forEach(element => {
            element.style.cursor = 'pointer';
            element.title = 'Click to copy';
            element.addEventListener('click', function() {
                navigator.clipboard.writeText(this.textContent).then(() => {
                    const originalBg = this.style.backgroundColor;
                    this.style.backgroundColor = '#c6f6d5';
                    setTimeout(() => {
                        this.style.backgroundColor = originalBg;
                    }, 500);
                });
            });
        });
    </script>
</body>
</html>