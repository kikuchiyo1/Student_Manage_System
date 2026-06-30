package com.scms.controller;

import com.scms.ai.ClassAnalysisService;
import com.scms.ai.ScoreValidationService;
import com.scms.ai.WeaknessService;
import com.scms.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 教师端 AI 功能 Controller
 * - AI 班级学情统计
 * - AI 学生薄弱点识别
 * - AI 成绩合理性校验
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/ai/teacher")
public class AiTeacherController {

    @Autowired
    private ClassAnalysisService classAnalysisService;
    @Autowired
    private WeaknessService weaknessService;
    @Autowired
    private ScoreValidationService scoreValidationService;

    /**
     * AI 班级学情统计
     */
    @GetMapping("/analysis/{courseId}")
    public Result<Map<String, Object>> analysis(@PathVariable Long courseId) {
        return Result.success(classAnalysisService.analyze(courseId));
    }

    /**
     * AI 学生薄弱点识别（重点关注名单）
     */
    @GetMapping("/weakness")
    public Result<List<Map<String, Object>>> weaknessList() {
        return Result.success(weaknessService.identifyWeakStudents());
    }

    /**
     * AI 单个学生薄弱点详细分析
     */
    @GetMapping("/weakness/{studentId}")
    public Result<Map<String, Object>> weaknessDetail(@PathVariable Long studentId) {
        return Result.success(weaknessService.analyzeStudent(studentId));
    }

    /**
     * AI 成绩合理性校验
     */
    @GetMapping("/score-check/{courseId}")
    public Result<Map<String, Object>> scoreCheck(@PathVariable Long courseId) {
        return Result.success(scoreValidationService.validate(courseId));
    }

    /**
     * AI 成绩录入前预检
     */
    @GetMapping("/score-check/pre")
    public Result<Map<String, Object>> scoreCheckPre(@RequestParam Long courseId, @RequestParam BigDecimal score) {
        return Result.success(scoreValidationService.validateBeforeInput(courseId, score));
    }
}
