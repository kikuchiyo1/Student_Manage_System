package com.scms.controller;

import com.scms.ai.CourseEvaluationService;
import com.scms.ai.CourseRecommendService;
import com.scms.ai.RiskWarningService;
import com.scms.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端 AI 功能 Controller
 * - AI 课程推荐
 * - AI 选课风险预警
 * - AI 课程测评分析
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/ai/student")
public class AiStudentController {

    @Autowired
    private CourseRecommendService recommendService;
    @Autowired
    private RiskWarningService riskWarningService;
    @Autowired
    private CourseEvaluationService evaluationService;

    /**
     * AI 智能课程推荐
     */
    @GetMapping("/recommend/{studentId}")
    public Result<List<Map<String, Object>>> recommend(@PathVariable Long studentId) {
        return Result.success(recommendService.recommend(studentId));
    }

    /**
     * AI 选课风险预警（选课前预检）
     */
    @GetMapping("/warning")
    public Result<Map<String, Object>> warning(@RequestParam Long studentId, @RequestParam Long courseId) {
        return Result.success(riskWarningService.check(studentId, courseId));
    }

    /**
     * AI 课程测评分析
     */
    @GetMapping("/evaluate/{courseId}")
    public Result<Map<String, Object>> evaluate(@PathVariable Long courseId) {
        return Result.success(evaluationService.evaluate(courseId));
    }
}
