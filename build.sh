#!/bin/bash

# Build script for Agenda Management System
# This script compiles all Java source files

echo "========================================"
echo "     Building Agenda Management System"
echo "========================================"
echo ""

# Create bin directory if it doesn't exist
mkdir -p bin

# Clean bin directory
echo "Cleaning bin directory..."
rm -f bin/agenda/*.class 2>/dev/null
rm -f bin/agenda/exception/*.class 2>/dev/null
rmdir bin/agenda/exception 2>/dev/null
rmdir bin/agenda 2>/dev/null

# Compile source files
echo "Compiling Java source files..."
javac -d bin -encoding UTF-8 -sourcepath src src/agenda/AgendaApp.java

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "     Build completed successfully!"
    echo "========================================"
else
    echo ""
    echo "========================================"
    echo "     Build failed!"
    echo "========================================"
    exit 1
fi

echo ""
