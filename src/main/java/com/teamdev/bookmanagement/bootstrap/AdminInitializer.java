package com.teamdev.bookmanagement.bootstrap;

import com.teamdev.bookmanagement.entity.User;
import com.teamdev.bookmanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化测试账号与普通测试用户。
 * 密码统一为 123456，用 BCryptPasswordEncoder 现场加密，
 * 避免在 db/init.sql 里写死 bcrypt 密文（看起来像乱码）。
 * 固定 id：1=测试账号 admin，2/3=普通用户 user1/user2，
 * 与 db/init.sql 中 borrow_record / announcement 引用的用户 id 保持一致。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    /** 测试环境统一密码（测试账号、普通测试用户都用它） */
    private static final String TEST_PASSWORD = "123456";

    @Value("${app.admin.username}")
    private String adminUsername;

    private final BCryptPasswordEncoder passwordEncoder;
    private final UserService userService;

    @Override
    public void run(String... args) {
        createUserIfAbsent(1L, adminUsername, 2); // 测试账号（一号通吃）
        createUserIfAbsent(2L, "user1", 0);       // 普通用户
        createUserIfAbsent(3L, "user2", 0);       // 普通用户
    }

    private void createUserIfAbsent(Long id, String username, Integer role) {
        if (userService.lambdaQuery().eq(User::getId, id).exists()) {
            return;
        }
        if (userService.lambdaQuery().eq(User::getUsername, username).exists()) {
            log.warn("用户名 {} 已存在，跳过创建", username);
            return;
        }
        userService.save(User.builder()
                .id(id)
                .username(username)
                .password(passwordEncoder.encode(TEST_PASSWORD))
                .role(role)
                .status(1)
                .build());
        log.info("初始化账号 {}（角色 {}）完成", username, role);
    }
}
