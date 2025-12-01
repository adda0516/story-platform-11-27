package com.storyplatform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security配置类
 * 禁用默认的安全配置，允许认证接口无需认证即可访问
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF保护，因为我们使用JWT进行认证
            .csrf().disable()
            // 允许所有请求访问，因为我们使用自定义的JWT拦截器进行认证
            .authorizeRequests()
                .anyRequest().permitAll()
            // 禁用默认的表单登录
            .and()
            .formLogin().disable()
            // 禁用默认的HTTP基本认证
            .httpBasic().disable();
        
        return http.build();
    }
}
