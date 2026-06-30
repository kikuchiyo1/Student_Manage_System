package com.scms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.entity.ClassInfo;
import com.scms.mapper.ClassInfoMapper;
import com.scms.service.ClassInfoService;
import org.springframework.stereotype.Service;

/**
 * 班级 Service 实现
 *
 * @author SCMS
 */
@Service
public class ClassInfoServiceImpl extends ServiceImpl<ClassInfoMapper, ClassInfo> implements ClassInfoService {
}
