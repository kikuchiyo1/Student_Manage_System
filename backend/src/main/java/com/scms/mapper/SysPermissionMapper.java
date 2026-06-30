package com.scms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scms.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限菜单 Mapper
 *
 * @author SCMS
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /**
     * 查询某角色的可见菜单
     */
    @Select("SELECT * FROM sys_permission WHERE role = #{role} AND visible = 1 ORDER BY sort")
    List<SysPermission> selectByRole(@Param("role") String role);
}
