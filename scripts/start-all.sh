#!/bin/bash

echo "Starting 4 Player Commander Simulator..."
echo "======================================="

# Change to project directory
cd "$(dirname "$0")" || exit 1

# Start backend in background
echo "Starting Spring Boot Backend on port 8081..."
cd backend
nohup mvn spring-boot:run > ../backend.log 2>&1 &
BACKEND_PID=$!
cd ..

echo "Backend started with PID: $BACKEND_PID"

# Start frontend in background  
echo "Starting Angular Frontend on port 4201..."
cd frontend
nohup ng serve --port 4201 > ../frontend.log 2>&1 &
FRONTEND_PID=$!
cd ..

echo "Frontend started with PID: $FRONTEND_PID"

echo "======================================="
echo "Services started successfully!"
echo "Backend PID: $BACKEND_PID"
echo "Frontend PID: $FRONTEND_PID"
echo "======================================="

echo ""
echo "Press Enter to keep scripts running..."
read -r

# Keep the script running
while true; do
    sleep 1
done