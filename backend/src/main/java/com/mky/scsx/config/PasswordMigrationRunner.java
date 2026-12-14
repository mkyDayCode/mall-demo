package com.mky.scsx.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mky.scsx.mapper.UserMapper;
import com.mky.scsx.pojo.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 一次性密码迁移：应用启动时把库中现存的明文密码全部替换为 BCrypt 密文。
 *
 * 设计要点：
 * 1. 幂等——已是 BCrypt 密文（$2a$/$2b$/$2y$ 开头、长度 60）的账号直接跳过，
 *    所以应用可以反复重启，不会重复加密、不会破坏已有密文。
 * 2. 不需要预先知道明文——直接把当前字段值当作明文再 encode 一次即可，
 *    因为迁移前库里的密码本来就是明文。
 * 3. 用 updateById 只更新 password 列（其它字段为 null，MyBatis-Plus 默认 NOT_NULL 策略会忽略）。
 */
@Component
public class PasswordMigrationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PasswordMigrationRunner.class);

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        List<User> users = userMapper.selectList(new QueryWrapper<>());
        if (users == null || users.isEmpty()) {
            return;
        }

        int migrated = 0;
        for (User user : users) {
            String raw = user.getPassword();
            if (isBcryptHash(raw)) {
                continue;
            }
            if (raw == null || raw.isEmpty()) {
                continue;
            }
            User update = new User();
            update.setUserId(user.getUserId());
            update.setPassword(passwordEncoder.encode(raw));
            userMapper.updateById(update);
            migrated++;
            log.info("用户[{}]的密码已由明文迁移为 BCrypt 密文", user.getUsername());
        }

        if (migrated > 0) {
            log.info("密码迁移完成，共迁移 {} 个账号", migrated);
        }
    }

    /**
     * 判断是否已是 BCrypt 密文：形如 $2a$10$... / $2b$... / $2y$...，总长度 60。
     */
    private boolean isBcryptHash(String value) {
        if (value == null || value.length() != 60) {
            return false;
        }
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
