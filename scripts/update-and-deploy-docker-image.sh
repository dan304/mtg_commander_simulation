#!/usr/bin/env bash
set -euo pipefail

project_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
container_name="commander-simulator"
image_name="commander-simulator:local"
host_port="${HOST_PORT:-8082}"

: "${SPRING_DATASOURCE_USERNAME:?Set SPRING_DATASOURCE_USERNAME before deploying}"
: "${SPRING_DATASOURCE_PASSWORD:?Set SPRING_DATASOURCE_PASSWORD before deploying}"
: "${APP_ADMIN_PASSWORD:?Set APP_ADMIN_PASSWORD before deploying}"

if [[ ! "$host_port" =~ ^[0-9]{1,5}$ ]] || ((10#$host_port < 1 || 10#$host_port > 65535)); then
    echo "HOST_PORT must be a port number between 1 and 65535." >&2
    exit 1
fi

for command in docker curl; do
    if ! command -v "$command" >/dev/null 2>&1; then
        echo "Required command not found: $command" >&2
        exit 1
    fi
done
if ! docker info >/dev/null 2>&1; then
    echo "Docker is not available. Start Docker and try again." >&2
    exit 1
fi

mkdir -p "$project_root/art-images" "$project_root/db-backups"
docker_root="$project_root"
host_options=()
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
        docker_root="$(cygpath -m "$project_root")"
        export MSYS_NO_PATHCONV=1
        ;;
    Linux*)
        host_options+=(--add-host host.docker.internal:host-gateway)
        ;;
esac
extra_env=()
if [[ -n "${SPRING_DATASOURCE_URL:-}" ]]; then
    extra_env+=(-e SPRING_DATASOURCE_URL)
fi
if [[ -n "${APP_OLLAMA_URL:-}" ]]; then
    extra_env+=(-e APP_OLLAMA_URL)
fi

old_id="$(docker ps -aq --filter "name=^/${container_name}$")"
old_stopped=false
old_renamed=false
new_id=""
suffix="$(date +%Y%m%d%H%M%S)-$$"
previous_name="${container_name}-previous-${suffix}"
failed_name="${container_name}-failed-${suffix}"
deployed=false

rollback() {
    local status=$?
    trap - EXIT
    if [[ "$deployed" != true ]]; then
        echo "Deployment failed; restoring the previous container when possible." >&2
        if [[ -n "$new_id" ]]; then
            if ! docker stop "$new_id" >/dev/null; then
                echo "Could not stop the failed container $new_id." >&2
            fi
            if docker rename "$new_id" "$failed_name"; then
                echo "Failed container retained as $failed_name for inspection." >&2
            else
                echo "Could not rename failed container $new_id; manual recovery is required." >&2
            fi
        fi
        if [[ "$old_renamed" == true ]]; then
            if ! docker rename "$old_id" "$container_name"; then
                echo "Could not restore the previous container name; container ID: $old_id." >&2
            fi
        fi
        if [[ "$old_stopped" == true ]]; then
            if ! docker start "$old_id" >/dev/null; then
                echo "Could not restart the previous container $old_id." >&2
            fi
        fi
    fi
    exit "$status"
}
trap rollback EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

if [[ -n "$old_id" ]]; then
    old_running="$(docker inspect --format '{{.State.Running}}' "$old_id")"
    if [[ "$old_running" == true ]]; then
        auto_remove="$(docker inspect --format '{{.HostConfig.AutoRemove}}' "$old_id")"
        if [[ "$auto_remove" == true ]]; then
            echo "The existing container uses --rm and would be deleted when stopped." >&2
            echo "Back up any container-only data and stop it manually before deploying." >&2
            exit 1
        fi
        echo "Stopping the existing $container_name container..."
        docker stop "$old_id" >/dev/null
        old_stopped=true
    fi
fi

echo "Compiling the frontend and backend and building $image_name..."
docker build --pull -t "$image_name" "$docker_root"

if [[ -n "$old_id" ]]; then
    docker rename "$old_id" "$previous_name"
    old_renamed=true
fi

new_id="$(docker create --name "$container_name" --restart unless-stopped \
    -p "127.0.0.1:${host_port}:8082" \
    -e SPRING_DATASOURCE_USERNAME -e SPRING_DATASOURCE_PASSWORD -e APP_ADMIN_PASSWORD \
    "${extra_env[@]}" "${host_options[@]}" \
    --mount "type=bind,source=${docker_root}/art-images,target=/app/art-images" \
    --mount "type=bind,source=${docker_root}/db-backups,target=/app/db-backups" \
    "$image_name")"
docker start "$new_id" >/dev/null

url="http://127.0.0.1:${host_port}"
for ((attempt = 0; attempt < 120; attempt++)); do
    if curl --fail --silent --max-time 2 --noproxy '*' "$url/api/database/overview" >/dev/null; then
        deployed=true
        echo "Commander Simulator is ready at $url"
        if [[ "$old_renamed" == true ]]; then
            echo "Previous container retained as $previous_name."
        fi
        exit 0
    fi
    running="$(docker inspect --format '{{.State.Running}}' "$new_id")"
    if [[ "$running" != true ]]; then
        echo "The new container exited. Inspect its logs with docker logs $new_id." >&2
        exit 1
    fi
    sleep 1
done
echo "The new container did not become ready. Inspect its logs with docker logs $new_id." >&2
exit 1
