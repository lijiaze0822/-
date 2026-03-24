package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.InventoryLog;
import com.lta.mapper.InventoryLogMapper;
import com.lta.service.InventoryLogService;
import org.springframework.stereotype.Service;

@Service
public class InventoryLogServiceImpl extends ServiceImpl<InventoryLogMapper, InventoryLog> implements InventoryLogService {
}
