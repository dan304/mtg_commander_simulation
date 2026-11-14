#!/bin/bash

echo "Stopping PostgreSQL Database..."
echo "=============================="

# Change to project directory
cd "$(dirname "$0")" || exit 1

CONTAINER_NAME="commander-db"

# Check if container is running
if docker ps --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"; then
    echo "Stopping database container..."
    docker stop ${CONTAINER_NAME}
    echo "Database container stopped."
else
    echo "Database container is not running."
fi

echo "=============================="
echo "Database stopped successfully!"
echo "=============================="

echo ""
echo "Press Enter to close this window..."
read -r