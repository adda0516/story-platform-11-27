package com.storyplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.storyplatform.mapper")
public class StoryPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(StoryPlatformApplication.class, args);
    }
}