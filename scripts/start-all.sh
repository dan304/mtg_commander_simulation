#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)" || exit 1
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)" || exit 1
RUN_DIR="$SCRIPT_DIR/.run"
FRONTEND_DIR="$PROJECT_ROOT/frontend/src/main/frontend"

echo "Starting 4 Player Commander Simulator..."

for command in mvn java node curl; do
    if ! command -v "$command" > /dev/null 2>&1; then
        echo "Required command not found: $command" >&2
        exit 1
    fi
done

mkdir -p "$RUN_DIR" || exit 1
if [ -e "$RUN_DIR/backend.pid" ] || [ -e "$RUN_DIR/frontend.pid" ]; then
    echo "Managed service state already exists. Run scripts/stop-all.sh before starting again." >&2
    exit 1
fi

if [ ! -f "$FRONTEND_DIR/node_modules/@angular/cli/bin/ng.js" ]; then
    echo "Angular CLI is not installed in $FRONTEND_DIR. Install the frontend dependencies first." >&2
    exit 1
fi

for url in "http://localhost:8082/" "http://localhost:4201/"; do
    if curl --silent --max-time 2 --noproxy localhost "$url" > /dev/null; then
        echo "A service is already responding at $url; refusing to start another." >&2
        exit 1
    fi
done

cd "$PROJECT_ROOT" || exit 1
echo "Building the webapp and backend..."
if ! mvn -pl webapp -am -DskipTests package; then
    echo "Maven build failed; services were not started." >&2
    exit 1
fi

wait_for_service() {
    local name="$1" pid="$2" url="$3" log="$4"
    local attempt
    for ((attempt = 0; attempt < 120; attempt++)); do
        if ! kill -0 "$pid" 2>/dev/null; then
            echo "$name exited during startup. Check $log." >&2
            return 1
        fi
        if curl --fail --silent --max-time 2 --noproxy localhost "$url" > /dev/null \
            && kill -0 "$pid" 2>/dev/null; then
            return 0
        fi
        sleep 1
    done
    echo "$name did not become ready in time. Check $log." >&2
    return 1
}

token="commander-simulator-backend-$$-$(date +%s)"
echo "Starting backend on port 8082..."
nohup java "-Dcommander.simulator.instance=$token" -jar \
    "$PROJECT_ROOT/webapp/target/webapp-0.0.1-SNAPSHOT.jar" > "$PROJECT_ROOT/backend.log" 2>&1 &
BACKEND_PID=$!
if ! printf '%s %s\n' "$BACKEND_PID" "$token" > "$RUN_DIR/backend.pid"; then
    echo "Could not record backend PID; stopping it." >&2
    kill "$BACKEND_PID"
    exit 1
fi
if ! wait_for_service "Backend" "$BACKEND_PID" "http://localhost:8082/api/game/slots" "$PROJECT_ROOT/backend.log"; then
    bash "$SCRIPT_DIR/stop-all.sh"
    exit 1
fi

token="commander-simulator-frontend-$$-$(date +%s)"
echo "Starting frontend on port 4201..."
if ! cd "$FRONTEND_DIR"; then
    bash "$SCRIPT_DIR/stop-all.sh"
    exit 1
fi
nohup node "--title=$token" node_modules/@angular/cli/bin/ng.js serve --port 4201 \
    > "$PROJECT_ROOT/frontend.log" 2>&1 &
FRONTEND_PID=$!
if ! printf '%s %s\n' "$FRONTEND_PID" "$token" > "$RUN_DIR/frontend.pid"; then
    echo "Could not record frontend PID; stopping it." >&2
    kill "$FRONTEND_PID"
    bash "$SCRIPT_DIR/stop-all.sh"
    exit 1
fi
if ! wait_for_service "Frontend" "$FRONTEND_PID" "http://localhost:4201/" "$PROJECT_ROOT/frontend.log"; then
    bash "$SCRIPT_DIR/stop-all.sh"
    exit 1
fi

echo "Services are ready: backend http://localhost:8082, frontend http://localhost:4201"
echo "Stop them with scripts/stop-all.sh."
