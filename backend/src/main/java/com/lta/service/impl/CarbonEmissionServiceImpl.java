package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.CarbonEmission;
import com.lta.mapper.CarbonEmissionMapper;
import com.lta.service.CarbonEmissionService;
import org.springframework.stereotype.Service;

@Service
public class CarbonEmissionServiceImpl extends ServiceImpl<CarbonEmissionMapper, CarbonEmission> implements CarbonEmissionService {
}
