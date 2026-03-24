package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.WarningRecord;
import com.lta.mapper.WarningRecordMapper;
import com.lta.service.WarningRecordService;
import org.springframework.stereotype.Service;

@Service
public class WarningRecordServiceImpl extends ServiceImpl<WarningRecordMapper, WarningRecord> implements WarningRecordService {
}
