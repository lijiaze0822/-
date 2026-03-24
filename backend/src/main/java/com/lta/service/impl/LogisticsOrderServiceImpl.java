package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.LogisticsOrder;
import com.lta.mapper.LogisticsOrderMapper;
import com.lta.service.LogisticsOrderService;
import org.springframework.stereotype.Service;

@Service
public class LogisticsOrderServiceImpl extends ServiceImpl<LogisticsOrderMapper, LogisticsOrder> implements LogisticsOrderService {
}
