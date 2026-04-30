package com.pet.adoption;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 宠物救助领养平台 - 主应用类
 *
 * 功能描述：
 * - 流浪猫狗救援救助管理平台后端服务
 * - 基于Spring Boot 3.2.x + Spring Data JPA + MySQL
 * - 提供宠物管理、领养申请、论坛交流、消息通知等功能
 *
 * @author sunhui
 * @since 1.0.0
 */
@SpringBootApplication
public class PetAdoptionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetAdoptionApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  🐱 宠物救助领养平台启动成功！");
        System.out.println("  📡 服务地址: http://localhost:8080/api");
        System.out.println("========================================\n");
    }
}
