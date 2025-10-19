package com.proxy.backend.controller;

import com.proxy.backend.dto.ProxyRequest;
import com.proxy.backend.dto.ProxyResponse;
import com.proxy.backend.service.ProxyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/proxy")
public class ProxyController {
    
    @Autowired
    private ProxyService proxyService;
    
    @PostMapping("/process")
    public ResponseEntity<ProxyResponse> processRequest(@RequestBody ProxyRequest proxyRequest) {
        ProxyResponse response = proxyService.processRequest(proxyRequest);
        return ResponseEntity.ok(response);
    }
}