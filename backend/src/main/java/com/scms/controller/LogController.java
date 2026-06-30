package com.scms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scms.common.Result;
import com.scms.entity.OperationLog;
import com.scms.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 操作日志 Controller
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/logs")
public class LogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") Integer current,
                          @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(operationLogService.page(new Page<>(current, size)));
    }

    /**
     * 风险等级统计（AI权限校验数据源）
     */
    @GetMapping("/risk")
    public Result<List<Map<String, Object>>> riskStat() {
        return Result.success(operationLogService.statRiskLevel());
    }

    /**
     * 高风险日志列表
     */
    @GetMapping("/high-risk")
    public Result<List<OperationLog>> highRisk(@RequestParam(defaultValue = "20") int limit) {
        return Result.success(operationLogService.selectHighRisk(limit));
    }
}
