#!/bin/bash

# XLS Comparator Script

if [ $# -lt 2 ]; then
    echo "Usage: $0 <file1.xlsx> <file2.xlsx> [key_columns]"
    echo "Example: $0 data1.xlsx data2.xlsx"
    echo "Example: $0 data1.xlsx data2.xlsx \"ID,Name\""
    exit 1
fi

echo "Building XLS Comparator..."
mvn clean compile -q

if [ $? -eq 0 ]; then
    echo "Build successful! Comparing files..."
    echo
    
    if [ $# -eq 3 ]; then
        mvn exec:java -q -Dexec.args="$1 $2 $3"
    else
        mvn exec:java -q -Dexec.args="$1 $2"
    fi
else
    echo "Build failed!"
    exit 1
fi