package com.scms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.entity.SysPermission;
import com.scms.mapper.SysPermissionMapper;
import com.scms.service.SysPermissionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 权限菜单 Service 实现
 *
 * @author SCMS
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Override
    public List<SysPermission> selectByRole(String role) {
        return baseMapper.selectByRole(role);
    }
}
