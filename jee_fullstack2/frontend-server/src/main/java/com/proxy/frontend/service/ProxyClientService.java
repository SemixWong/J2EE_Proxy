package com.proxy.frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.proxy.frontend.dto.ProxyRequest;
import com.proxy.frontend.dto.ProxyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class ProxyClientService {
    
    @Value("${backend.proxy.host}")
    private String backendHost;
    
    @Value("${backend.proxy.port}")
    private int backendPort;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public ProxyResponse sendProxyRequest(ProxyRequest proxyRequest) {
        try {
            // 构建后端代理服务器的URL
            String backendUrl = "http://" + backendHost + ":" + backendPort + "/proxy/process";
            
            // 创建连接
            URL url = new URL(backendUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // 设置请求方法和头信息
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);
            
            // 发送请求体
            String jsonInputString = objectMapper.writeValueAsString(proxyRequest);
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            
            // 读取响应
            int statusCode = connection.getResponseCode();
            if (statusCode == 200) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    return objectMapper.readValue(response.toString(), ProxyResponse.class);
                }
            } else {
                return new ProxyResponse(statusCode, "", "Backend proxy server error");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ProxyResponse(500, "", "Error communicating with backend proxy server: " + e.getMessage());
        }
    }
}