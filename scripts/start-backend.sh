#!/bin/bash
# Starts only the backend on port 8082, stopping a java process that already uses the port.

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)" || exit 1
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)" || exit 1

bash "$SCRIPT_DIR/stop-backend.sh" || exit 1

cd "$PROJECT_ROOT" || exit 1
echo "Building the webapp and backend..."
mvn -pl webapp -am -DskipTests package || exit 1

echo "Starting backend on port 8082 (log: backend.log)..."
nohup java -jar "$PROJECT_ROOT/webapp/target/webapp-0.0.1-SNAPSHOT.jar" > "$PROJECT_ROOT/backend.log" 2>&1 &
BACKEND_PID=$!

for ((attempt = 0; attempt < 120; attempt++)); do
    if ! kill -0 "$BACKEND_PID" 2>/dev/null; then
        echo "Backend exited during startup. Check backend.log." >&2
        exit 1
    fi
    if curl --fail --silent --max-time 2 --noproxy localhost "http://localhost:8082/api/game/slots" > /dev/null; then
        echo "Backend is ready at http://localhost:8082 (stop with scripts/stop-backend.sh)."
        exit 0
    fi
    sleep 1
done

echo "Backend did not become ready in time. Check backend.log." >&2
exit 1
