package com.vaccine.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 生成BCrypt密码哈希
 */
public class GeneratePassword {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String password = "admin123";
        String hash = encoder.encode(password);
        
        System.out.println("========================================");
        System.out.println("Spring Security BCrypt 密码生成");
        System.out.println("========================================");
        System.out.println("明文密码: " + password);
        System.out.println("BCrypt哈希: " + hash);
        System.out.println();
        System.out.println("验证密码匹配: " + encoder.matches(password, hash));
        System.out.println("========================================");
        System.out.println();
        System.out.println("请执行以下SQL更新数据库:");
        System.out.println();
        System.out.println("UPDATE admin_user");
        System.out.println("SET password = '" + hash + "'");
        System.out.println("WHERE username = 'admin';");
        System.out.println("========================================");
    }
}



