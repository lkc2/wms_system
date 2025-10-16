package com.example.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.addAllowedOrigin("*"); // 1、設置訪問源地址
        corsConfiguration.addAllowedHeader("*"); // 2、設置訪問源請求頭
        corsConfiguration.addAllowedMethod("*"); // 3、設置訪問源請求方法
        source.registerCorsConfiguration("/**", corsConfiguration); // 4、對接口配置跨域設置
        return new CorsFilter(source);
    }
}
