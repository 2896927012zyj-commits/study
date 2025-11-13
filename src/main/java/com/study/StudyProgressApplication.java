package com.study;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@SpringBootApplication
public class StudyProgressApplication {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(StudyProgressApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:study_progress.db");
            Statement stmt = conn.createStatement();
            
            // 创建学习记录表
            String recordsTable = "CREATE TABLE IF NOT EXISTS study_records (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "subject TEXT NOT NULL, " +
                    "duration REAL NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "notes TEXT, " +
                    "photo_path TEXT, " +
                    "user_id INTEGER NOT NULL, " +
                    "created_at TEXT NOT NULL, " +
                    "FOREIGN KEY(user_id) REFERENCES users(id)" +
                    ")";
            stmt.execute(recordsTable);
            
            // 如果表已存在但没有新字段，尝试添加
            try {
                stmt.execute("ALTER TABLE study_records ADD COLUMN photo_path TEXT");
            } catch (Exception e) {
                // 字段已存在，忽略错误
            }
            try {
                stmt.execute("ALTER TABLE study_records ADD COLUMN user_id INTEGER");
            } catch (Exception e) {
                // 字段已存在，忽略错误
            }
            
            // 创建用户表
            String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL UNIQUE, " +
                    "password TEXT NOT NULL, " +
                    "email TEXT, " +
                    "role TEXT NOT NULL DEFAULT 'USER', " +
                    "created_at TEXT NOT NULL" +
                    ")";
            stmt.execute(usersTable);
            
            stmt.close();
            conn.close();
            
            // 使用JdbcTemplate检查并创建管理员账户
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
            Integer adminCount = jdbcTemplate.queryForObject(checkAdmin, Integer.class);
            
            // 如果没有管理员，创建默认管理员账户（用户名：root，密码：123）
            if (adminCount == null || adminCount == 0) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                String bcryptHash = encoder.encode("123");
                
                String insertAdmin = "INSERT INTO users (username, password, email, role, created_at) VALUES (?, ?, ?, ?, datetime('now'))";
                jdbcTemplate.update(insertAdmin, "root", bcryptHash, "root@example.com", "ADMIN");
                
                System.out.println("========================================");
                System.out.println("默认管理员账户已创建");
                System.out.println("用户名: root");
                System.out.println("密码: 123");
                System.out.println("========================================");
            }
            
            System.out.println("数据库初始化完成");
            System.out.println("服务器启动成功: http://localhost:8080");
        } catch (Exception e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

