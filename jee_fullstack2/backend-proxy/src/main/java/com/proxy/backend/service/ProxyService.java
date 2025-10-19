package com.proxy.backend.service;

import com.proxy.backend.dto.ProxyRequest;
import com.proxy.backend.dto.ProxyResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Semaphore;

@Service
public class ProxyService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProxyService.class);
    
    // 用于限制并发连接数的信号量
    private final Semaphore concurrentConnections;
    
    public ProxyService() {
        // 默认最大并发连接数为3
        this.concurrentConnections = new Semaphore(3);
    }
    
    public ProxyService(int maxConcurrentConnections) {
        this.concurrentConnections = new Semaphore(maxConcurrentConnections);
    }
    
    public ProxyResponse processRequest(ProxyRequest proxyRequest) {
        try {
            // 获取许可，限制并发连接数
            concurrentConnections.acquire();
            
            logger.info("Processing proxy request to: {}", proxyRequest.getUrl());
            
            // 创建目标URL连接
            URL url = new URL(proxyRequest.getUrl());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // 设置请求方法
            connection.setRequestMethod(proxyRequest.getMethod());
            
            // 设置请求头
            if (proxyRequest.getHeaders() != null && !proxyRequest.getHeaders().isEmpty()) {
                // 这里简化处理，实际应用中需要解析headers字符串
                connection.setRequestProperty("User-Agent", "Proxy-Service/1.0");
            }
            
            // 如果有请求体，发送请求体
            if (proxyRequest.getBody() != null && !proxyRequest.getBody().isEmpty() && 
                ("POST".equals(proxyRequest.getMethod()) || "PUT".equals(proxyRequest.getMethod()))) {
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = proxyRequest.getBody().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }
            }
            
            // 读取响应
            int statusCode = connection.getResponseCode();
            String responseHeaders = connection.getHeaderFields().toString();
            
            // 读取响应体
            StringBuilder responseBody = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    responseBody.append(responseLine.trim());
                }
            } catch (IOException e) {
                // 处理错误响应
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(connection.getErrorStream(), "utf-8"))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        responseBody.append(responseLine.trim());
                    }
                } catch (Exception ex) {
                    logger.error("Error reading error response", ex);
                }
            }
            
            logger.info("Proxy request completed with status: {}", statusCode);
            
            return new ProxyResponse(statusCode, responseHeaders, responseBody.toString());
            
        } catch (Exception e) {
            logger.error("Error processing proxy request", e);
            return new ProxyResponse(500, "", "Proxy Error: " + e.getMessage());
        } finally {
            // 释放许可
            concurrentConnections.release();
        }
    }
}