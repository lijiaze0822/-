package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.Vehicle;
import com.lta.mapper.VehicleMapper;
import com.lta.service.VehicleService;
import org.springframework.stereotype.Service;

@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {
}
