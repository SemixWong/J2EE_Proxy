# CORS跨域问题修复说明

## 🐛 问题描述

**现象**: 浏览器显示 "Failed to fetch"

**原因**: CORS跨域限制

从截图可以看到：
- ✅ curl命令测试成功 (返回200状态码)
- ❌ 浏览器请求失败 (CORS错误)

这说明后端API工作正常，但是浏览器的同源策略阻止了JavaScript的fetch请求。

## 🔧 解决方案

### 1. 在ProxyController添加@CrossOrigin注解

**文件**: `frontend-server/src/main/java/com/proxy/frontend/controller/ProxyController.java`

```java
@RestController
@RequestMapping("/api/proxy")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS})
public class ProxyController {
}
```

### 2. 在WebConfig添加全局CORS配置

**文件**: `frontend-server/src/main/java/com/proxy/frontend/config/WebConfig.java`

```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    // 配置CORS,允许跨域请求
    registry.addMapping("/**")
            .allowedOrigins("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(false)
            .maxAge(3600);
}
```

## 📋 部署步骤

### 步骤1: 重新编译前端服务器

```bash
cd frontend-server
mvn clean package
```

### 步骤2: 停止旧服务

如果前端服务器正在运行，先停止它（Ctrl+C）

### 步骤3: 启动服务器

```bash
mvn tomcat7:run
```

或者如果使用独立Tomcat：

```bash
# 复制war包到Tomcat
cp target/frontend-server.war /path/to/tomcat/webapps/

# 重启Tomcat
/path/to/tomcat/bin/shutdown.sh
/path/to/tomcat/bin/startup.sh
```

### 步骤4: 清除浏览器缓存

在测试浏览器中：
- 按 `Ctrl + Shift + Delete` 清除缓存
- 或者按 `Ctrl + F5` 强制刷新

### 步骤5: 重新测试

1. 访问: `http://185.77.225.123:8080/`
2. 输入测试URL: `http://httpbin.org/get`
3. 点击"前往"
4. 应该能正常显示结果

## 🔍 验证CORS配置

### 方法1: 浏览器开发者工具

1. 打开浏览器开发者工具 (F12)
2. 切换到 **Network** 标签页
3. 发起请求
4. 查看请求的Response Headers，应该包含：

```
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
Access-Control-Allow-Headers: *
```

### 方法2: curl命令测试OPTIONS请求

```bash
curl -X OPTIONS http://185.77.225.123:8080/api/proxy/forward \
  -H "Origin: http://185.77.225.123:8080" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Content-Type" \
  -v
```

应该看到类似响应：
```
< HTTP/1.1 200 OK
< Access-Control-Allow-Origin: *
< Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
< Access-Control-Allow-Headers: *
```

## 📊 CORS工作原理

### 为什么curl可以但浏览器不行？

```
curl命令:
    ↓ 直接发送HTTP请求
    ✅ 没有同源策略限制
    ✅ 可以成功

浏览器JavaScript:
    ↓ 受浏览器安全策略限制
    ↓ 检查CORS响应头
    ❌ 如果没有正确的CORS头，请求被阻止
```

### CORS预检请求 (Preflight)

对于复杂请求（如POST with JSON），浏览器会先发送OPTIONS请求：

```
1. 浏览器发送 OPTIONS 请求 (预检)
   ↓
2. 服务器返回 CORS 响应头
   ↓
3. 浏览器检查响应头
   ↓
4. 如果允许，发送实际的 POST 请求
   ↓
5. 服务器处理并返回结果
```

## ⚠️ 注意事项

### 生产环境建议

当前配置允许所有来源 (`allowedOrigins("*")`), 这在开发环境可以，但**生产环境建议限制来源**：

```java
registry.addMapping("/**")
        .allowedOrigins("http://185.77.225.123:8080")  // 只允许特定域名
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
        .allowedHeaders("*")
        .allowCredentials(true)  // 如果需要携带cookie
        .maxAge(3600);
```

### allowCredentials注意事项

如果设置 `allowCredentials(true)`, 则：
- 不能使用 `allowedOrigins("*")`
- 必须指定具体的域名

## 🎯 测试清单

部署后请验证以下功能：

- [ ] 访问首页 `http://185.77.225.123:8080/`
- [ ] 页面样式正常显示
- [ ] 输入 `http://httpbin.org/get` 并提交
- [ ] 能正常显示JSON响应
- [ ] 输入 `http://httpbin.org/html` 并提交
- [ ] 能正常显示HTML页面
- [ ] 点击页面内链接能自动代理
- [ ] 浏览器Console无CORS错误

## 🔄 如果仍然失败

### 检查1: 确认服务器已重启

```bash
# 查看进程
ps aux | grep tomcat

# 或检查端口
netstat -tlnp | grep 8080
```

### 检查2: 查看服务器日志

```bash
tail -f /path/to/tomcat/logs/catalina.out
```

查找错误信息

### 检查3: 浏览器Console

打开F12开发者工具，查看：
- Console标签页 - 查看JavaScript错误
- Network标签页 - 查看请求详情

### 检查4: 确认配置生效

访问: `http://185.77.225.123:8080/api/proxy/forward`

直接在浏览器地址栏访问，应该看到Spring的错误页面（因为没有POST数据），但不应该是404。

## 📝 技术细节

### Spring MVC CORS配置层级

1. **@CrossOrigin注解** (Controller级别)
   - 只对该Controller生效
   - 优先级最高

2. **WebMvcConfigurer.addCorsMappings** (全局级别)
   - 对所有匹配路径生效
   - 作为默认配置

3. **CorsFilter** (过滤器级别)
   - 最底层的实现
   - 可以做更复杂的逻辑

我们采用了方案1+2的组合，确保万无一失。

## ✅ 预期结果

修复后，浏览器Network面板应该显示：

```
Request URL: http://185.77.225.123:8080/api/proxy/forward
Request Method: POST
Status Code: 200 OK

Response Headers:
    Access-Control-Allow-Origin: *
    Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
    Access-Control-Allow-Headers: *
    Content-Type: application/json
```

---

**修复完成时间**: 2025-10-19
**修复状态**: ✅ 已完成，待部署验证
