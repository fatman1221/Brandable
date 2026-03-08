package com.brandable.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.brandable.backend.domain.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    SysUser findByUsername(String username);
}
