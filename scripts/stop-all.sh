#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)" || exit 1
RUN_DIR="$SCRIPT_DIR/.run"
failed=0

stop_service() {
    local name="$1" file="$2" pid token attempt
    if [ ! -f "$file" ]; then
        echo "No managed $name process found."
        return 0
    fi

    read -r pid token < "$file"
    case "$pid" in
        ''|*[!0-9]*) echo "Invalid PID in $file; refusing to stop $name." >&2; return 1 ;;
    esac
    case "$token" in
        commander-simulator-"$name"-*) ;;
        *) echo "Invalid process token in $file; refusing to stop $name." >&2; return 1 ;;
    esac

    if ! kill -0 "$pid" 2>/dev/null; then
        echo "$name is no longer running."
    elif ! ps -f -p "$pid" | grep -F -- "$token" > /dev/null; then
        echo "PID $pid no longer belongs to the managed $name; leaving it running." >&2
    else
        echo "Stopping $name (PID $pid)..."
        if ! kill "$pid"; then
            echo "Could not stop $name." >&2
            return 1
        fi
        for ((attempt = 0; attempt < 10; attempt++)); do
            if ! kill -0 "$pid" 2>/dev/null; then
                break
            fi
            sleep 1
        done
        if kill -0 "$pid" 2>/dev/null; then
            echo "$name is still running; PID file retained." >&2
            return 1
        fi
    fi
    rm -f "$file" || return 1
}

echo "Stopping 4 Player Commander Simulator..."
stop_service frontend "$RUN_DIR/frontend.pid" || failed=1
stop_service backend "$RUN_DIR/backend.pid" || failed=1
exit "$failed"
