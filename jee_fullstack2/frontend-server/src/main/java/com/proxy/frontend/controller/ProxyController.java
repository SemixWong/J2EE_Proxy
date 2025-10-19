package com.proxy.frontend.controller;

import com.proxy.frontend.dto.ProxyRequest;
import com.proxy.frontend.dto.ProxyResponse;
import com.proxy.frontend.service.ProxyClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proxy")
public class ProxyController {
    
    @Autowired
    private ProxyClientService proxyClientService;
    
    @PostMapping("/forward")
    public ResponseEntity<ProxyResponse> forwardRequest(@RequestBody ProxyRequest proxyRequest) {
        ProxyResponse response = proxyClientService.sendProxyRequest(proxyRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}