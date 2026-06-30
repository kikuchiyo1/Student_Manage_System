package com.scms.controller;

import com.scms.common.Result;
import com.scms.service.SelectionService;
import com.scms.vo.ScoreStatVO;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 成绩 Controller：成绩录入、查询、统计
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/scores")
public class ScoreController {

    @Autowired
    private SelectionService selectionService;

    /**
     * 录入单个成绩
     */
    @PostMapping("/input")
    public Result<Void> input(@RequestBody Map<String, Object> params) {
        Long selectionId = Long.valueOf(params.get("selectionId").toString());
        BigDecimal score = new BigDecimal(params.get("score").toString());
        selectionService.inputScore(selectionId, score);
        return Result.success("成绩录入成功", null);
    }

    /**
     * 批量录入成绩
     * params: { selectionIds:[], scores:[] }
     */
    @PostMapping("/batch")
    public Result<Void> batch(@RequestBody Map<String, List<Object>> params) {
        List<Object> idList = params.get("selectionIds");
        List<Object> scoreList = params.get("scores");
        if (idList == null || scoreList == null || idList.size() != scoreList.size()) {
            return Result.error("参数不匹配");
        }
        List<Long> selectionIds = new java.util.ArrayList<>(idList.size());
        List<BigDecimal> scores = new java.util.ArrayList<>(scoreList.size());
        for (int i = 0; i < idList.size(); i++) {
            selectionIds.add(Long.valueOf(idList.get(i).toString()));
            scores.add(new BigDecimal(scoreList.get(i).toString()));
        }
        selectionService.batchInputScore(selectionIds, scores);
        return Result.success("批量录入成功", null);
    }

    /**
     * 课程成绩列表（含学生信息）
     */
    @GetMapping("/course/{courseId}")
    public Result<List<SelectionVO>> listByCourse(@PathVariable Long courseId) {
        return Result.success(selectionService.selectByCourseId(courseId));
    }

    /**
     * 学生成绩单
     */
    @GetMapping("/student/{studentId}")
    public Result<?> listByStudent(@PathVariable Long studentId) {
        return Result.success(selectionService.selectByStudentId(studentId));
    }

    /**
     * 课程成绩统计（AI学情分析数据源）
     */
    @GetMapping("/stat/{courseId}")
    public Result<ScoreStatVO> stat(@PathVariable Long courseId) {
        return Result.success(selectionService.statCourseScore(courseId));
    }
}
