package com.proxy.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

@Configuration
@PropertySource("classpath:application.properties")
public class AppConfig {
    
    private final Environment env;
    
    public AppConfig(Environment env) {
        this.env = env;
    }
    
    @Bean
    public Integer backendProxyPort() {
        return env.getProperty("backend.proxy.port", Integer.class);
    }
    
    @Bean
    public Integer maxConcurrentConnections() {
        return env.getProperty("concurrent.max.connections", Integer.class);
    }
}