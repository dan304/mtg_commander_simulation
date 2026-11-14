#!/bin/bash

echo "Stopping 4 Player Commander Simulator..."
echo "======================================="

# Find and kill backend process
echo "Searching for Spring Boot backend processes..."
BACKEND_PIDS=$(ps aux | grep -i "spring-boot" | grep -v grep | awk '{print $2}')
if [ ! -z "$BACKEND_PIDS" ]; then
    echo "Stopping backend processes: $BACKEND_PIDS"
    kill $BACKEND_PIDS 2>/dev/null
    sleep 2
    
    # Check if processes are still running and kill forcefully if needed
    for pid in $BACKEND_PIDS; do
        if ps -p $pid > /dev/null 2>&1; then
            echo "Forcefully killing backend process $pid"
            kill -9 $pid 2>/dev/null
        fi
    done
else
    echo "No backend processes found"
fi

# Find and kill frontend process  
echo "Searching for Angular frontend processes..."
FRONTEND_PIDS=$(ps aux | grep -i "ng serve" | grep -v grep | awk '{print $2}')
if [ ! -z "$FRONTEND_PIDS" ]; then
    echo "Stopping frontend processes: $FRONTEND_PIDS"
    kill $FRONTEND_PIDS 2>/dev/null
    sleep 2
    
    # Check if processes are still running and kill forcefully if needed
    for pid in $FRONTEND_PIDS; do
        if ps -p $pid > /dev/null 2>&1; then
            echo "Forcefully killing frontend process $pid"
            kill -9 $pid 2>/dev/null
        fi
    done
else
    echo "No frontend processes found"
fi

echo "======================================="
echo "Services stopped successfully!"
echo "======================================="

echo ""
echo "Press Enter to close this window..."
read -r