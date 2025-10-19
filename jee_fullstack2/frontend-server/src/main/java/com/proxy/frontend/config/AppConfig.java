package com.proxy.frontend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
@PropertySource("classpath:application.properties")
public class AppConfig {
    
    private final Environment env;
    
    public AppConfig(Environment env) {
        this.env = env;
    }
    
    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(env.getProperty("frontend.database.url"));
        dataSource.setUsername(env.getProperty("frontend.database.username"));
        dataSource.setPassword(env.getProperty("frontend.database.password"));
        dataSource.setDriverClassName(env.getProperty("frontend.database.driver"));
        return dataSource;
    }
    
    @Bean
    public String backendProxyHost() {
        return env.getProperty("backend.proxy.host");
    }
    
    @Bean
    public Integer backendProxyPort() {
        return env.getProperty("backend.proxy.port", Integer.class);
    }
    
    @Bean
    public Integer frontendServerPort() {
        return env.getProperty("frontend.server.port", Integer.class);
    }
    
    @Bean
    public Integer maxConcurrentConnections() {
        return env.getProperty("concurrent.max.connections", Integer.class);
    }
}