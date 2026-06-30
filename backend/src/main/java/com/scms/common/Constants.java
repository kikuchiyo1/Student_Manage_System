package com.scms.common;

/**
 * 系统常量定义
 *
 * @author SCMS
 */
public class Constants {

    /** 角色：管理员 */
    public static final String ROLE_ADMIN = "ADMIN";
    /** 角色：教师 */
    public static final String ROLE_TEACHER = "TEACHER";
    /** 角色：学生 */
    public static final String ROLE_STUDENT = "STUDENT";

    /** 选课状态：已选未结课 */
    public static final String SELECT_STATUS_SELECTED = "SELECTED";
    /** 选课状态：已结课 */
    public static final String SELECT_STATUS_FINISHED = "FINISHED";
    /** 选课状态：已退选 */
    public static final String SELECT_STATUS_DROPPED = "DROPPED";

    /** 课程状态：开放选课 */
    public static final String COURSE_STATUS_OPEN = "OPEN";
    /** 课程状态：已关闭 */
    public static final String COURSE_STATUS_CLOSED = "CLOSED";

    /** 请求头 token 字段名 */
    public static final String HEADER_TOKEN = "Authorization";

    /** 当前登录用户存入 request 的 key */
    public static final String CURRENT_USER = "currentUser";

    /** 不需要登录即可访问的路径 */
    public static final String[] EXCLUDE_PATHS = {
            "/login",
            "/register",
            "/qa/**",
            "/favicon.ico"
    };

    private Constants() {
    }
}
