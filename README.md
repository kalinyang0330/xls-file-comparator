# XLS File Comparator

A comprehensive Java web application to compare two Excel files using HSQLDB for data processing and analysis. This application provides both command-line and web-based interfaces for comparing Excel files and generating detailed reports.

## 🚀 Features

- **Excel File Support**: Read XLS/XLSX files using Apache POI
- **Database Processing**: Load data into HSQLDB in-memory database for efficient comparison
- **Intelligent Comparison**: Identify differences, additions, and deletions between files
- **Multiple Output Formats**: Generate detailed reports in TXT and CSV formats
- **Web Interface**: User-friendly web UI for file uploads and results viewing
- **Flexible Key Columns**: Specify custom key columns for record matching
- **Real-time Results**: Instant comparison results with detailed difference analysis

## 🛠 Technologies Used

- **Java 17** - Core application language
- **Maven** - Build and dependency management
- **Apache POI** - Excel file processing
- **HSQLDB** - In-memory database for data comparison
- **JSP/Servlets** - Web interface
- **Jetty** - Embedded web server
- **JSTL** - JSP Standard Tag Library
- **Bootstrap CSS** - Responsive web design

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Web browser (for web interface)

## 🚀 Quick Start

### Web Interface (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd xls-comparator
   ```

2. **Start the web server**
   ```bash
   mvn jetty:run
   ```

3. **Access the application**
   - Open your browser to: `http://localhost:12000/xls-comparator`
   - Upload two Excel files
   - Specify key columns for comparison
   - View detailed results and download reports

### Command Line Interface

1. **Compile the project**
   ```bash
   mvn compile
   ```

2. **Run comparison**
   ```bash
   mvn exec:java -Dexec.mainClass="com.example.xlscomparator.XlsComparatorApp" -Dexec.args="file1.xlsx file2.xlsx"
   ```

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/example/xlscomparator/
│   │   ├── ComparisonResult.java      # Data model for comparison results
│   │   ├── DatabaseManager.java       # HSQLDB connection and operations
│   │   ├── DataLoader.java            # Excel to database data loading
│   │   ├── FileComparator.java        # Core comparison logic
│   │   ├── XlsComparatorApp.java      # Command-line interface
│   │   ├── XlsReader.java             # Excel file reading utilities
│   │   └── web/
│   │       ├── DownloadServlet.java   # Report download handler
│   │       └── FileUploadServlet.java # File upload and processing
│   └── webapp/
│       ├── WEB-INF/web.xml           # Web application configuration
│       ├── css/style.css             # Application styling
│       ├── index.jsp                 # File upload interface
│       └── results.jsp               # Comparison results display
├── test/                             # Unit tests (future enhancement)
└── pom.xml                          # Maven configuration
```

## 🔧 Configuration

### Key Columns
- Specify which columns to use as unique identifiers for record matching
- Default: Uses the first column as key
- Multiple key columns supported (comma-separated)

### File Formats
- Supports both .xls and .xlsx formats
- Automatically detects file format
- Handles various Excel data types (text, numbers, dates)

## 📊 Comparison Results

The application provides three types of analysis:

1. **Records Only in File 1**: Data present in first file but missing in second
2. **Records Only in File 2**: Data present in second file but missing in first  
3. **Modified Records**: Records with same key but different values

### Output Formats

- **Web Interface**: Interactive HTML results with color-coded differences
- **TXT Report**: Detailed text-based comparison report
- **CSV Export**: Machine-readable format for further analysis

## 🎯 Use Cases

- **Data Migration Validation**: Verify data integrity after system migrations
- **Version Comparison**: Compare different versions of datasets
- **Quality Assurance**: Identify discrepancies in data processing
- **Audit Trails**: Generate reports for compliance and auditing
- **Data Synchronization**: Identify differences between systems

## 🔍 Example Usage

### Web Interface
1. Navigate to the upload page
2. Select two Excel files to compare
3. Specify key columns (e.g., "ID" or "ID,Name")
4. Click "Compare Files"
5. Review results and download reports

### Command Line
```bash
# Compare two files using default settings
mvn exec:java -Dexec.mainClass="com.example.xlscomparator.XlsComparatorApp" -Dexec.args="employees_old.xlsx employees_new.xlsx"

# Results will be saved as:
# - comparison_report.txt (detailed report)
# - comparison_export.csv (CSV format)
```

## 🚧 Future Enhancements

- [ ] Support for multiple sheets per file
- [ ] Advanced filtering and sorting options
- [ ] Email report delivery
- [ ] REST API endpoints
- [ ] Database persistence for comparison history
- [ ] Batch file processing
- [ ] Custom comparison rules
- [ ] Integration with cloud storage services

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the GitHub repository
- Check the documentation in the `/docs` folder
- Review the example files in `/sample-data`

## 🏗 Architecture

The application follows a layered architecture:

- **Presentation Layer**: JSP pages and servlets for web interface
- **Business Layer**: Core comparison logic and file processing
- **Data Layer**: HSQLDB for temporary data storage and SQL-based comparison
- **Integration Layer**: Apache POI for Excel file handling

This design ensures separation of concerns and makes the application maintainable and extensible.