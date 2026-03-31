package com.thanhhai.pm25_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    // Đăng ký RestTemplate như một Bean để Spring Boot quản lý và dùng chung cho toàn hệ thống
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}