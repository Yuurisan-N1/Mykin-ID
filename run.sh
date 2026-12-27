#!/usr/bin/env bash
set -u

BINARY="./target/release/mykin-id"
LOG_FILE="mykin-id.log"
SESSION_NAME="mykin-id"

session_running() {
    screen -list 2>/dev/null | grep -q "[.]${SESSION_NAME}[[:space:]]"
}

build_release() {
    echo "Building the release binary"
    if ! cargo build --release; then
        echo "The build failed so fix the errors above and run ./run.sh build again"
        exit 1
    fi
}

needs_build() {
    [ ! -x "$BINARY" ] && return 0
    [ -n "$(find src Cargo.toml Cargo.lock -newer "$BINARY" -print -quit 2>/dev/null)" ]
}

ensure_binary() {
    if needs_build; then
        build_release
    fi
}

case "${1:-run}" in
    build)
        build_release
        ;;
    login)
        ensure_binary
        "$BINARY" login
        ;;
    run)
        ensure_binary
        "$BINARY" run ${2:+"$2"}
        ;;
    once)
        ensure_binary
        "$BINARY" once ${2:+"$2"}
        ;;
    session|accounts)
        ensure_binary
        "$BINARY" "$1"
        ;;
    probe)
        ensure_binary
        "$BINARY" probe ${2:+"$2"}
        ;;
    selftest)
        ensure_binary
        "$BINARY" selftest
        ;;
    bg)
        if ! command -v screen >/dev/null 2>&1; then
            echo "screen is missing so install it or run ./run.sh run instead"
            exit 1
        fi
        if session_running; then
            echo "Session ${SESSION_NAME} is already running so attach with screen -r ${SESSION_NAME}"
            exit 0
        fi
        build_release
        screen -dmS "$SESSION_NAME" bash -c "$BINARY run 2>&1 | tee -a $LOG_FILE"
        sleep 2
        echo "Started in the background so attach with screen -r ${SESSION_NAME} and read ${LOG_FILE}"
        ;;
    screen)
        if session_running; then
            screen -r "$SESSION_NAME"
        else
            echo "No running session named ${SESSION_NAME}"
        fi
        ;;
    stop)
        if session_running; then
            screen -S "${SESSION_NAME}.${SESSION_NAME}" -X quit 2>/dev/null || screen -S "$SESSION_NAME" -X quit
            echo "Stopped ${SESSION_NAME}"
        else
            echo "No running session named ${SESSION_NAME}"
        fi
        ;;
    *)
        echo "Usage: ./run.sh [build|login|run|once|accounts|session|probe|selftest|bg|screen|stop] [account]"
        exit 1
        ;;
esac
