#!/bin/bash

# XLS Comparator Demo Script

echo "Building XLS Comparator..."
mvn clean compile -q

if [ $? -eq 0 ]; then
    echo "Build successful! Running demo..."
    echo
    java -cp "target/classes:$(mvn dependency:build-classpath -q -Dmdep.outputFile=/dev/stdout)" com.example.xlscomparator.Demo
else
    echo "Build failed!"
    exit 1
fi