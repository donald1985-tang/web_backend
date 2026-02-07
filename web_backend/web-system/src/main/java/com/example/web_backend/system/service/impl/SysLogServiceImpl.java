package com.example.web_backend.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web_backend.system.entity.SysLog;
import com.example.web_backend.system.mapper.SysLogMapper;
import com.example.web_backend.system.service.ISysLogService;
import org.springframework.stereotype.Service;

@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements ISysLogService {
}
