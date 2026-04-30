package com.brandable.backend.config;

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
        String encoded = passwordEncoder.encode("123456");
        insertUserIfAbsent("student01", "张一凡", encoded, "student", "计算机学院", "计科2301", "20230001");
        insertUserIfAbsent("teacher01", "李老师", encoded, "teacher", "计算机学院", null, null);
        insertUserIfAbsent("admin01", "管理员", encoded, "admin", "信息中心", null, null);
        insertUserIfAbsent("student02", "王晓宁", encoded, "student", "机械学院", "机电2302", "20230002");
        insertUserIfAbsent("student03", "陈思远", encoded, "student", "经管学院", "工商2301", "20230003");
        insertUserIfAbsent("teacher02", "周老师", encoded, "teacher", "机械学院", null, null);
        insertUserIfAbsent("teacher03", "孙老师", encoded, "teacher", "经管学院", null, null);
        insertMerchantIfAbsent("merchant01", "青年轻食工坊店长", encoded, 1L);
        insertMerchantIfAbsent("merchant02", "校园打印中心店长", encoded, 2L);
    }

    private void insertUserIfAbsent(String username, String fullName, String password, String roleCode,
                                    String department, String className, String studentNo) {
        if (sysUserMapper.findByUsername(username) != null) {
            return;
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPasswordHash(password);
        user.setRoleCode(roleCode);
        user.setDepartment(department);
        user.setClassName(className);
        user.setStudentNo(studentNo);
        user.setStatus("ENABLED");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);
    }

    private void insertMerchantIfAbsent(String username, String fullName, String password, Long merchantId) {
        if (sysUserMapper.findByUsername(username) != null) {
            return;
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPasswordHash(password);
        user.setRoleCode("merchant");
        user.setDepartment("商家");
        user.setMerchantId(merchantId);
        user.setStatus("ENABLED");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);
    }
}
