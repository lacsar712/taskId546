package com.food;

import com.food.entity.User;
import com.food.repository.UserRepository;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 美食管理系统主应用入口
 */
@SpringBootApplication
@EnableCaching
@EnableJpaAuditing
@MapperScan("com.food.mapper")
public class FoodApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // 重置 admin 用户密码
            User admin = userRepository.findByUsername("admin").orElse(null);
            if (admin != null) {
                admin.setPassword(passwordEncoder.encode("123456"));
                userRepository.save(admin);
                System.out.println("Admin password reset to 123456");
            }
            
            // 重置 user 用户密码
            User user = userRepository.findByUsername("user").orElse(null);
            if (user != null) {
                user.setPassword(passwordEncoder.encode("123456"));
                userRepository.save(user);
                System.out.println("User password reset to 123456");
            }
        };
    }
}
