#!/bin/bash

echo "Starting Network Proxy Service..."

# 确保target目录存在
echo "Ensuring target directories exist..."
mkdir -p /root/jee_fullstack2/frontend-server/target
mkdir -p /root/jee_fullstack2/backend-proxy/target

# 编译整个项目
echo "Compiling the project..."
mvn clean package
if [ $? -ne 0 ]; then
    echo "Compilation failed. Exiting."
    exit 1
fi

# 检查端口是否被占用
check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null; then
        echo "Port $port is already in use. Please stop the process using this port or change the configuration."
        exit 1
    fi
}

echo "Checking port availability..."
check_port 8080
check_port 9090

# 确保日志文件存在且可写
touch /root/jee_fullstack2/frontend-server/target/frontend.log
touch /root/jee_fullstack2/backend-proxy/target/backend.log

# 启动前端服务器
echo "Starting Frontend Server on port 8080..."
cd frontend-server
nohup mvn jetty:run > target/frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend Server started with PID: $FRONTEND_PID"
echo $FRONTEND_PID > target/frontend.pid
cd ..

# 启动后端代理服务器
echo "Starting Backend Proxy Server on port 9090..."
cd backend-proxy
nohup mvn jetty:run > target/backend.log 2>&1 &
BACKEND_PID=$!
echo "Backend Proxy Server started with PID: $BACKEND_PID"
echo $BACKEND_PID > target/backend.pid
cd ..

# 等待服务启动完成
echo "Waiting for servers to initialize... (30 seconds)"
sleep 15

# 检查进程是否仍在运行
if ! kill -0 $FRONTEND_PID 2>/dev/null; then
    echo "Frontend Server process has terminated. Check frontend.log for details."
    echo "Last 100 lines of frontend.log:"
    tail -100 frontend-server/target/frontend.log
    exit 1
fi

if ! kill -0 $BACKEND_PID 2>/dev/null; then
    echo "Backend Proxy Server process has terminated. Check backend.log for details."
    echo "Last 100 lines of backend.log:"
    tail -100 backend-proxy/target/backend.log
    exit 1
fi

# 更准确地检查服务是否正常运行
echo "Checking if services are responding..."

# 等待更长时间以确保服务完全启动
sleep 15

FRONTEND_STATUS=1
BACKEND_STATUS=1

# 重试机制检查服务状态
echo "Testing Frontend Server connectivity..."
for i in {1..5}; do
    if curl -s --max-time 10 http://localhost:8080/api/users > /dev/null; then
        echo "Frontend Server is running successfully!"
        FRONTEND_STATUS=0
        break
    else
        echo "Attempt $i: Frontend Server not responding yet, waiting..."
        sleep 5
    fi
done

echo "Testing Backend Proxy Server connectivity..."
for i in {1..5}; do
    if curl -s --max-time 10 -X POST http://localhost:8080/api/proxy/forward \
       -H "Content-Type: application/json" \
       -d '{"method":"GET","url":"http://httpbin.org/get","headers":"","body":""}' > /dev/null; then
        echo "Backend Proxy Server is running successfully!"
        BACKEND_STATUS=0
        break
    else
        echo "Attempt $i: Backend Proxy Server not responding yet, waiting..."
        sleep 5
    fi
done

if [ $FRONTEND_STATUS -ne 0 ]; then
    echo "Frontend Server failed to start properly."
    if [ -f frontend-server/target/frontend.log ]; then
        echo "Last 100 lines of frontend.log:"
        tail -100 frontend-server/target/frontend.log
    else
        echo "Frontend log file does not exist."
    fi
fi

if [ $BACKEND_STATUS -ne 0 ]; then
    echo "Backend Proxy Server failed to start properly."
    if [ -f backend-proxy/target/backend.log ]; then
        echo "Last 100 lines of backend.log:"
        tail -100 backend-proxy/target/backend.log
    else
        echo "Backend log file does not exist."
    fi
fi

if [ $FRONTEND_STATUS -eq 0 ] && [ $BACKEND_STATUS -eq 0 ]; then
    echo "Both servers started successfully!"
else
    echo "One or more servers failed to start properly."
    exit 1
fi

echo "Frontend Server: http://localhost:8080"
echo "Backend Proxy Server: http://localhost:9090"
echo "Press Ctrl+C to stop the servers"

# 保存PID到文件以便停止脚本使用
echo $FRONTEND_PID > /tmp/frontend-proxy.pid
echo $BACKEND_PID > /tmp/backend-proxy.pid

# 监控进程状态
cleanup() {
    echo 'Stopping servers...'
    if [ -f /tmp/frontend-proxy.pid ]; then
        FRONTEND_PID=$(cat /tmp/frontend-proxy.pid)
        kill $FRONTEND_PID 2>/dev/null
        rm /tmp/frontend-proxy.pid
    fi
    if [ -f /tmp/backend-proxy.pid ]; then
        BACKEND_PID=$(cat /tmp/backend-proxy.pid)
        kill $BACKEND_PID 2>/dev/null
        rm /tmp/backend-proxy.pid
    fi
    exit 0
}

trap cleanup INT TERM

# 持续监控进程
while true; do
    if ! kill -0 $FRONTEND_PID 2>/dev/null; then
        echo "Frontend Server process has terminated unexpectedly!"
        break
    fi
    
    if ! kill -0 $BACKEND_PID 2>/dev/null; then
        echo "Backend Proxy Server process has terminated unexpectedly!"
        break
    fi
    
    sleep 10
done

echo "One or more services have stopped. Exiting."
exit 1
