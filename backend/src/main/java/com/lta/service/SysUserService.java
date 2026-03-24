package com.lta.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lta.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    SysUser findByUsername(String username);
}
