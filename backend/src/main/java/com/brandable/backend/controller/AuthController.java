package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.dto.LoginRequest;
import com.brandable.backend.dto.LoginResponse;
import com.brandable.backend.dto.RegisterRequest;
import com.brandable.backend.domain.SysUser;
import com.brandable.backend.mapper.SysUserMapper;
import com.brandable.backend.security.JwtService;
import com.brandable.backend.security.UserContext;
import com.brandable.backend.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", principal.getId());
        userInfo.put("username", principal.getUsername());
        userInfo.put("fullName", principal.getFullName());
        userInfo.put("department", principal.getDepartment());
        userInfo.put("className", principal.getClassName());
        userInfo.put("studentNo", principal.getStudentNo());
        userInfo.put("merchantId", principal.getMerchantId());
        userInfo.put("role", principal.getRole());
        return ApiResponse.ok(new LoginResponse(token, principal.getRole(), userInfo));
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        if (!"student".equals(request.getRole()) && !"teacher".equals(request.getRole())) {
            return ApiResponse.fail("Role must be student or teacher");
        }
        if (sysUserMapper.findByUsername(request.getUsername()) != null) {
            return ApiResponse.fail("Username already exists");
        }
        if ("student".equals(request.getRole()) && (request.getStudentNo() == null || request.getStudentNo().isBlank())) {
            return ApiResponse.fail("Student number is required");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setFullName(request.getFullName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRoleCode(request.getRole());
        user.setDepartment(request.getDepartment());
        user.setClassName(request.getClassName());
        user.setStudentNo(request.getStudentNo());
        user.setStatus("ENABLED");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);

        return ApiResponse.ok(Map.of(
                "username", user.getUsername(),
                "role", user.getRoleCode(),
                "status", user.getStatus(),
                "message", "Registration successful"
        ));
    }

    @GetMapping("/profile")
    public ApiResponse<Map<String, Object>> profile() {
        UserPrincipal user = UserContext.currentUser();
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("fullName", user.getFullName());
        profile.put("department", user.getDepartment());
        profile.put("className", user.getClassName());
        profile.put("studentNo", user.getStudentNo());
        profile.put("merchantId", user.getMerchantId());
        profile.put("role", user.getRole());
        return ApiResponse.ok(profile);
    }
}
