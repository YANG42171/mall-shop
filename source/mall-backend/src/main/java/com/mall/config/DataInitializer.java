package com.mall.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 启动兜底：保证内置测试账号 admin / user 的密码为 123456（BCrypt）。
 * 即使 init.sql 中内置哈希因环境差异无法匹配，也会在首次启动时自动修正。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        ensureAccount("admin", "系统管理员", "admin");
        ensureAccount("user", "测试用户", "user");
    }

    private void ensureAccount(String username, String nickname, String role) {
        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("select id, password from sys_user where username = ?", username);
        String encoded = passwordEncoder.encode("123456");
        if (rows.isEmpty()) {
            jdbcTemplate.update(
                    "insert into sys_user(username,password,nickname,role) values(?,?,?,?)",
                    username, encoded, nickname, role);
            return;
        }
        String hash = String.valueOf(rows.get(0).get("password"));
        if (!passwordEncoder.matches("123456", hash)) {
            jdbcTemplate.update("update sys_user set password = ? where username = ?", encoded, username);
        }
    }
}
