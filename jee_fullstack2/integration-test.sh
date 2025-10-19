#!/bin/bash

echo "Running Integration Tests for Network Proxy Service..."

# 启动服务器
echo "Starting servers..."
./start-servers.sh &

# 等待服务器启动
sleep 10

# 测试1: 注册新用户
echo "Test 1: Registering a new user"
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"testpass","email":"test@example.com"}'
echo ""

# 测试2: 用户登录
echo "Test 2: User login"
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"testpass"}'
echo ""

# 测试3: 获取用户信息
echo "Test 3: Get user info"
curl -X GET http://localhost:8080/api/users/1
echo ""

# 测试4: 发送代理请求
echo "Test 4: Send proxy request"
curl -X POST http://localhost:8080/api/proxy/forward \
  -H "Content-Type: application/json" \
  -d '{"method":"GET","url":"http://httpbin.org/get","headers":"","body":""}'
echo ""

# 测试5: 并发测试
echo "Test 5: Concurrent requests test"
for i in {1..3}
do
   curl -X POST http://localhost:8080/api/proxy/forward \
     -H "Content-Type: application/json" \
     -d '{"method":"GET","url":"http://httpbin.org/get","headers":"","body":""}' &
done
wait
echo ""

echo "Integration tests completed!"

# 停止服务器
pkill -f "start-servers.sh"