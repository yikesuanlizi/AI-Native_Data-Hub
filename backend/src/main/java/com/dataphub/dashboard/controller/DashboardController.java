package com.dataphub.dashboard.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dataphub.common.R;
import com.dataphub.dashboard.vo.DashboardStatsVO;
import com.dataphub.datasource.mapper.DataSourceMapper;
import com.dataphub.metadata.mapper.MetaTableMapper;
import com.dataphub.sqlstudio.mapper.SqlHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SaCheckLogin
public class DashboardController {

    private final DataSourceMapper dataSourceMapper;
    private final MetaTableMapper metaTableMapper;
    private final SqlHistoryMapper sqlHistoryMapper;

    @GetMapping("/stats")
    public R<DashboardStatsVO> getStats() {
        DashboardStatsVO vo = new DashboardStatsVO();
        vo.setDatasourceCount(dataSourceMapper.selectCount(new LambdaQueryWrapper<>()));
        vo.setTableCount(metaTableMapper.selectCount(new LambdaQueryWrapper<>()));
        vo.setSqlCount(sqlHistoryMapper.selectCount(new LambdaQueryWrapper<>()));
        // AI 调用数暂无持久化表，返回 0 避免误导用户
        vo.setAiCallCount(0L);
        return R.ok(vo);
    }
}
