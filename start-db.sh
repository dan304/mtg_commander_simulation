#!/bin/bash

echo "Starting PostgreSQL Database..."
echo "=============================="

# Change to project directory
cd "$(dirname "$0")" || exit 1

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "Error: Docker daemon is not running!"
    echo "Please start Docker Desktop and try again."
    echo ""
    echo "Press Enter to close..."
    read -r
    exit 1
fi

# Check if database container is already running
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
    echo "Container name: ${CONTAINER_NAME}"
    echo "Port mapping: 25600:5432"
    echo "Database: commander_db"
    echo "User: commander_user"
    echo "Password: commander_password"
else
    echo "Error: Database container failed to start!"
    echo "Checking container logs:"
    docker logs ${CONTAINER_NAME}
    echo ""
    echo "Press Enter to close..."
    read -r
    exit 1
fi

echo "=============================="
echo "Database is ready for use!"
echo "=============================="

echo ""
echo "Press Enter to close this window..."
read -r