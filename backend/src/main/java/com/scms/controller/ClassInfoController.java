package com.scms.controller;

import com.scms.common.Result;
import com.scms.entity.ClassInfo;
import com.scms.service.ClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 班级管理 Controller
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/classes")
public class ClassInfoController {

    @Autowired
    private ClassInfoService classInfoService;

    @GetMapping
    public Result<?> list() {
        return Result.success(classInfoService.list());
    }

    @GetMapping("/{id}")
    public Result<ClassInfo> getById(@PathVariable Long id) {
        return Result.success(classInfoService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody ClassInfo classInfo) {
        classInfoService.save(classInfo);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ClassInfo classInfo) {
        classInfoService.updateById(classInfo);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        classInfoService.removeById(id);
        return Result.success();
    }
}
