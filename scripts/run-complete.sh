#!/bin/bash

echo "Starting Complete 4 Player Commander Simulator..."
echo "================================================"

# Change to the project root, regardless of the caller's current directory.
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT" || exit 1

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "Error: Docker daemon is not running!"
    echo "Please start Docker Desktop and try again."
    echo ""
    echo "Press Enter to close..."
    read -r
    exit 1
fi

# Start database
echo "Starting PostgreSQL Database..."
echo "=============================="
CONTAINER_NAME="commander-db"

if docker ps --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"; then
    echo "Database container is already running"
elif docker ps -a --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"; then
    echo "Database container exists but is not running, starting it..."
    docker start ${CONTAINER_NAME}
else
    echo "Creating and starting new database container..."
    # Run PostgreSQL container with proper configuration
    docker run -d \
        --name ${CONTAINER_NAME} \
        -e POSTGRES_DB=commander_db \
        -e POSTGRES_USER=commander_user \
        -e POSTGRES_PASSWORD=commander_password \
        -p 25600:5432 \
        --restart unless-stopped \
        postgres:15
fi

# Wait for database to be ready
echo "Waiting for database to start..."
sleep 5

# Check if container is running
if docker ps --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"; then
    echo "Database started successfully!"
else
    echo "Error: Database container failed to start!"
    echo "Checking container logs:"
    docker logs ${CONTAINER_NAME}
    echo ""
    echo "Press Enter to close..."
    read -r
    exit 1
fi

# Wait a bit more for database to be fully ready
sleep 3

echo "Database is ready!"

# Build the Maven reactor and start the executable webapp module.
echo "Building Spring Boot Backend and Webapp..."
if ! mvn -pl webapp -am -DskipTests package; then
    echo "Error: Maven build failed."
    exit 1
fi

echo "Starting Spring Boot Backend on port 8080..."
nohup java -jar webapp/target/webapp-0.0.1-SNAPSHOT.jar > backend.log 2>&1 &
BACKEND_PID=$!

echo "Backend started with PID: $BACKEND_PID"

# Wait for backend to initialize
echo "Waiting for backend to initialize..."
sleep 10

# Check that the backend API responds.
if curl --fail --silent http://localhost:8080/api/game/slots > /dev/null; then
    echo "Backend started successfully!"
else
    echo "Warning: Backend may not have started correctly. Check backend.log for details."
fi

echo "================================================"
echo "Complete simulator started!"
echo "Database: commander-db (port 25600)"
echo "Backend: http://localhost:8080"
echo "================================================"

echo ""
echo "Press Enter to keep scripts running..."
read -r

# Keep the script running
while true; do
    sleep 1
done