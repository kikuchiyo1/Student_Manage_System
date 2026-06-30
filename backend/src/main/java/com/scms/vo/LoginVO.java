package com.scms.vo;

import com.scms.entity.SysPermission;
import lombok.Data;

import java.util.List;

/**
 * 登录返回视图对象
 *
 * @author SCMS
 */
@Data
public class LoginVO {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    /** 学生ID/教师ID（按角色） */
    private Long bizId;
    /** 该角色可见菜单 */
    private List<SysPermission> menus;
}
