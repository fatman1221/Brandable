package com.brandable.backend.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.brandable.backend.domain.SysUser;
import com.brandable.backend.mapper.SysUserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Long count = sysUserMapper.selectCount(new QueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }

        String encoded = passwordEncoder.encode("123456");
        insertUser("student01", "Student One", encoded, "student", "Computer School");
        insertUser("teacher01", "Teacher One", encoded, "teacher", "Computer School");
        insertUser("admin01", "Admin One", encoded, "admin", "Info Center");
    }

    private void insertUser(String username, String fullName, String password, String roleCode, String department) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPasswordHash(password);
        user.setRoleCode(roleCode);
        user.setDepartment(department);
        user.setStatus("ENABLED");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);
    }
}
