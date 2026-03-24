package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.Inventory;
import com.lta.mapper.InventoryMapper;
import com.lta.service.InventoryService;
import org.springframework.stereotype.Service;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {
}
