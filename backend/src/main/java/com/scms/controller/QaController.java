package com.scms.controller;

import com.scms.ai.QaAssistantService;
import com.scms.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 智能问答助手 Controller（通用，所有角色可用）
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/qa")
public class QaController {

    @Autowired
    private QaAssistantService qaAssistantService;

    /**
     * 智能问答
     *
     * @param params {role, question}
     */
    @PostMapping("/ask")
    public Result<Map<String, Object>> ask(@RequestBody Map<String, String> params) {
        String role = params.getOrDefault("role", "STUDENT");
        String question = params.get("question");
        return Result.success(qaAssistantService.answer(role, question));
    }
}
