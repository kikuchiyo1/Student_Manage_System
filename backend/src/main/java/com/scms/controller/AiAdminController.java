package com.scms.controller;

import com.scms.ai.AdminAiService;
import com.scms.ai.AnomalyDetectService;
import com.scms.ai.PermissionCheckService;
import com.scms.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理员端 AI 功能 Controller
 * - AI 选课数据智能统计
 * - AI 异常数据筛查
 * - AI 智能权限校验
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/ai/admin")
public class AiAdminController {

    @Autowired
    private AdminAiService adminAiService;
    @Autowired
    private AnomalyDetectService anomalyDetectService;
    @Autowired
    private PermissionCheckService permissionCheckService;

    /**
     * AI 选课数据智能统计报告
     */
    @GetMapping("/report")
    public Result<Map<String, Object>> report() {
        return Result.success(adminAiService.generateReport());
    }

    /**
     * AI 异常数据筛查
     */
    @GetMapping("/anomaly")
    public Result<Map<String, Object>> anomaly() {
        return Result.success(anomalyDetectService.detect());
    }

    /**
     * AI 智能权限校验
     */
    @GetMapping("/permission")
    public Result<Map<String, Object>> permission() {
        return Result.success(permissionCheckService.check());
    }
}
