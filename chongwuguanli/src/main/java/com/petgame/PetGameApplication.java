package com.petgame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PetGameApplication {
    public static void main(String[] args) {
        SpringApplication.run(PetGameApplication.class, args);
        System.out.println("=================================================");
        System.out.println("🚀 宠物养成系统 Spring Boot 后端已成功启动！");
        System.out.println("👉 请浏览器访问: http://localhost:8080");
        System.out.println("=================================================");
    }
}
