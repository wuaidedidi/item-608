package com.ecommerce.config;

import com.ecommerce.entity.User;
import com.ecommerce.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保默认账户密码正确
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(String... args) throws Exception {
        ensureDefaultUser("admin", "系统管理员", "ADMIN", "admin@example.com");
        ensureDefaultUser("user1", "测试用户", "USER", "user1@example.com");
    }

    private void ensureDefaultUser(String username, String nickname, String role, String email) {
        logger.info("检查并初始化{}账户密码...", username);

        User user = userMapper.findByUsername(username);
        if (user == null) {
            logger.info("创建{}账户...", username);
            user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode("123456"));
            user.setNickname(nickname);
            user.setEmail(email);
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            logger.info("{}账户已创建", username);
            return;
        }

        if (!matchesDefaultPassword(user.getPassword())) {
            logger.info("更新{}账户密码...", username);
            user.setPassword(passwordEncoder.encode("123456"));
            if (user.getNickname() == null) {
                user.setNickname(nickname);
            }
            if (user.getEmail() == null) {
                user.setEmail(email);
            }
            if (user.getRole() == null) {
                user.setRole(role);
            }
            if (user.getStatus() == null) {
                user.setStatus(1);
            }
            userMapper.update(user);
            logger.info("{}账户密码已更新", username);
        } else {
            logger.info("{}账户密码验证通过", username);
        }
    }

    private boolean matchesDefaultPassword(String encodedPassword) {
        if (encodedPassword == null) {
            return false;
        }

        try {
            return passwordEncoder.matches("123456", encodedPassword);
        } catch (Exception ex) {
            logger.debug("密码校验失败，准备重置默认密码: {}", ex.getMessage());
            return false;
        }
    }
}
