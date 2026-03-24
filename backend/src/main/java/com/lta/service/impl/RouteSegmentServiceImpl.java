package com.lta.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lta.entity.RouteSegment;
import com.lta.mapper.RouteSegmentMapper;
import com.lta.service.RouteSegmentService;
import org.springframework.stereotype.Service;

@Service
public class RouteSegmentServiceImpl extends ServiceImpl<RouteSegmentMapper, RouteSegment> implements RouteSegmentService {
}
