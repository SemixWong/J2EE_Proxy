#!/bin/bash

echo "Stopping Network Proxy Service..."

# 从PID文件读取PID并停止进程
if [ -f /tmp/frontend-proxy.pid ]; then
    FRONTEND_PID=$(cat /tmp/frontend-proxy.pid)
    if kill -0 $FRONTEND_PID 2>/dev/null; then
        echo "Stopping Frontend Server (PID: $FRONTEND_PID)..."
        kill $FRONTEND_PID
        # 等待进程结束
        sleep 5
        # 如果进程仍未结束，强制杀死
        if kill -0 $FRONTEND_PID 2>/dev/null; then
            echo "Force killing Frontend Server..."
            kill -9 $FRONTEND_PID
        fi
    else
        echo "Frontend Server is not running."
    fi
    rm /tmp/frontend-proxy.pid
else
    echo "Frontend Server PID file not found."
fi

if [ -f /tmp/backend-proxy.pid ]; then
    BACKEND_PID=$(cat /tmp/backend-proxy.pid)
    if kill -0 $BACKEND_PID 2>/dev/null; then
        echo "Stopping Backend Proxy Server (PID: $BACKEND_PID)..."
        kill $BACKEND_PID
        # 等待进程结束
        sleep 5
        # 如果进程仍未结束，强制杀死
        if kill -0 $BACKEND_PID 2>/dev/null; then
            echo "Force killing Backend Proxy Server..."
            kill -9 $BACKEND_PID
        fi
    else
        echo "Backend Proxy Server is not running."
    fi
    rm /tmp/backend-proxy.pid
else
    echo "Backend Proxy Server PID file not found."
fi

echo "Servers stopped."
