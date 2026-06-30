package com.scms.common;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 请求上下文工具：获取当前登录用户信息
 *
 * @author SCMS
 */
public class ContextUtil {

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    /** 获取当前登录用户ID */
    public static Long getCurrentUserId() {
        HttpServletRequest request = getRequest();
        return request == null ? null : (Long) request.getAttribute(Constants.CURRENT_USER + "Id");
    }

    /** 获取当前登录用户角色 */
    public static String getCurrentRole() {
        HttpServletRequest request = getRequest();
        return request == null ? null : (String) request.getAttribute(Constants.CURRENT_USER + "Role");
    }

    /** 获取当前登录用户名 */
    public static String getCurrentName() {
        HttpServletRequest request = getRequest();
        return request == null ? null : (String) request.getAttribute(Constants.CURRENT_USER + "Name");
    }

    private ContextUtil() {
    }
}
