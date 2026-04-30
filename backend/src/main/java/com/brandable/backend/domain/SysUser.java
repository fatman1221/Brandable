package com.brandable.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String fullName;
    private String passwordHash;
    private String roleCode;
    private String department;
    private String className;
    private String studentNo;
    private Long merchantId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
