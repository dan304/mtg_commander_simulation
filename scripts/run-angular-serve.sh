#!/bin/bash

# Script to run ng serve and capture output
cd G:/project-mtg-commander-simulator/frontend/src/main/frontend || exit 1

echo "Starting Angular development server on port 4201..."
echo "==============================================="

# Run ng serve and redirect output to file
ng serve --port 4201 > angular-serve-feedback.txt 2>&1 &

# Get the PID of the background process
PID=$!

echo "Angular server started with PID: $PID"
echo "Output is being written to angular-serve-feedback.txt"

# Wait a moment to see if it starts properly
sleep 5

# Check if the process is still running
if ps -p $PID > /dev/null; then
    echo "Server is running successfully"
else
    echo "Server failed to start"
fi