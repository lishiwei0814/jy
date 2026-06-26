package com.aquaculture.service;

import com.aquaculture.entity.Pond;
import com.aquaculture.mapper.PondMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class PondService extends ServiceImpl<PondMapper, Pond> {
}
