#!/bin/bash
# Stops the java process listening on port 8082 (works in Git Bash on Windows and on Linux/macOS).

PORT=8082

find_listener_pid() {
    if command -v lsof > /dev/null 2>&1; then
        lsof -ti "tcp:$PORT" -sTCP:LISTEN 2>/dev/null | head -n 1
    else
        netstat -ano 2>/dev/null | tr -d '\r' | awk -v port=":$PORT" '$2 ~ port"$" && $4 == "LISTENING" {print $5; exit}'
    fi
}

is_java_process() {
    local pid="$1"
    if command -v tasklist > /dev/null 2>&1; then
        tasklist //FI "PID eq $pid" //NH 2>/dev/null | grep -qi '^java'
    else
        ps -p "$pid" -o comm= 2>/dev/null | grep -qi 'java'
    fi
}

kill_pid() {
    local pid="$1"
    if command -v taskkill > /dev/null 2>&1; then
        taskkill //PID "$pid" //T //F > /dev/null
    else
        kill "$pid"
    fi
}

pid="$(find_listener_pid)"
if [ -z "$pid" ] || [ "$pid" = "0" ]; then
    echo "Nothing is listening on port $PORT."
    exit 0
fi

if ! is_java_process "$pid"; then
    echo "Port $PORT is used by non-java process $pid; not stopping it." >&2
    exit 1
fi

echo "Stopping java process $pid on port $PORT..."
kill_pid "$pid"

for ((attempt = 0; attempt < 20; attempt++)); do
    if [ -z "$(find_listener_pid)" ]; then
        echo "Backend stopped."
        rm -f "$(cd "$(dirname "$0")" && pwd)/.run/backend.pid"
        exit 0
    fi
    sleep 1
done

echo "Process $pid is still listening on port $PORT." >&2
exit 1
