# 网络代理服务应用程序

这是一个支持并发的网络代理服务应用程序，使用J2EE技术栈实现。

## 系统架构

```
A: 客户端
B: 前端服务器 (处理用户管理、流量控制等业务逻辑)
C: 后端核心网络代理服务器 (专门处理网络请求转发和响应解析)
```

## 技术栈

- Java 11
- Spring MVC框架
- MySQL数据库
- Maven构建工具
- Jetty应用服务器

## 模块说明

### frontend-server (前端服务器B)
- 处理用户管理（注册、登录等）
- 管理流量控制
- 部署MySQL数据库
- 将需要网络代理的核心逻辑转发给后端服务器C

### backend-proxy (后端代理服务器C)
- 解析客户端A的网络请求并转发到目标地址
- 将目标响应解析并转发回客户端A
- 实现VPN功能

## 配置说明

### 前端服务器配置 (`frontend-server/src/main/resources/application.properties`)
- `frontend.server.port`: 前端服务器端口 (默认: 8080)
- `frontend.database.url`: MySQL数据库连接URL
- `frontend.database.username`: 数据库用户名
- `frontend.database.password`: 数据库密码
- `backend.proxy.host`: 后端代理服务器主机地址
- `backend.proxy.port`: 后端代理服务器端口
- `concurrent.max.connections`: 最大并发连接数

### 后端代理服务器配置 (`backend-proxy/src/main/resources/application.properties`)
- `backend.proxy.port`: 后端代理服务器端口 (默认: 9090)
- `concurrent.max.connections`: 最大并发连接数 (默认: 3)

## 数据库初始化

执行 `database/init.sql` 脚本初始化数据库:

```sql
CREATE DATABASE IF NOT EXISTS proxydb;
USE proxydb;
-- 创建用户表和代理日志表
-- 插入示例数据
```

## 部署和运行

### 方式1: 使用启动脚本
```bash
./start-servers.sh
```

### 方式2: 分别启动
```bash
# 在frontend-server目录下
mvn jetty:run

# 在backend-proxy目录下
mvn jetty:run
```

## API接口

### 用户管理接口
- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/{id}` - 获取用户信息
- `GET /api/users` - 获取所有用户

### 代理接口
- `POST /api/proxy/forward` - 转发代理请求到后端服务器

### 后端代理接口
- `POST /proxy/process` - 处理代理请求

## 并发支持

系统通过Semaphore机制限制最大并发连接数，默认为3个并发连接。

## 测试

运行集成测试:
```bash
./integration-test.sh
```