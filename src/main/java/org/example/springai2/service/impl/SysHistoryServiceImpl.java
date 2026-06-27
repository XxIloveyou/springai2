package org.example.springai2.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.springai2.entity.SysHistory;
import org.example.springai2.mapper.SysHistoryMapper;
import org.example.springai2.service.SysHistoryService;
import org.springframework.stereotype.Service;

@Service
public class SysHistoryServiceImpl extends ServiceImpl<SysHistoryMapper, SysHistory> implements SysHistoryService {
}
