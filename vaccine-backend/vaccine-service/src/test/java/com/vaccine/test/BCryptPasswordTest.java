package com.vaccine.test;

import cn.hutool.crypto.digest.BCrypt;

/**
 * BCrypt密码测试
 */
public class BCryptPasswordTest {

    public static void main(String[] args) {
        // 数据库中的密码哈希
        String dbPassword = "$2a$10$8wJZ2OrQff37I21sHvuLqOOxr9lOj4p.W4KeamT7Y07KI7erYahsy";
        
        // 测试各种可能的密码
        String[] testPasswords = {
            "admin123",
            "admin",
            "Admin123",
            "ADMIN123",
            "123456",
            "password"
        };
        
        System.out.println("=================================");
        System.out.println("BCrypt密码验证测试");
        System.out.println("=================================");
        System.out.println("数据库密码哈希: " + dbPassword);
        System.out.println();
        
        for (String password : testPasswords) {
            boolean matches = BCrypt.checkpw(password, dbPassword);
            System.out.println("测试密码: \"" + password + "\" -> " + (matches ? "✓ 匹配成功" : "✗ 不匹配"));
        }
        
        System.out.println();
        System.out.println("=================================");
        System.out.println("生成新的BCrypt密码哈希");
        System.out.println("=================================");
        
        // 生成新的密码哈希供参考
        String newPassword = "123456";
        String newHash = BCrypt.hashpw(newPassword);
        System.out.println("明文密码: " + newPassword);
        System.out.println("新哈希值: " + newHash);
        System.out.println("验证新哈希: " + BCrypt.checkpw(newPassword, newHash));
    }
}



