package com.dataphub.sqlstudio.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.sqlstudio.dto.SqlSnapshotDTO;
import com.dataphub.sqlstudio.entity.SqlSnapshot;
import com.dataphub.sqlstudio.mapper.SqlSnapshotMapper;
import com.dataphub.sqlstudio.service.SqlSnapshotService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * SQL 快照服务实现
 *
 * @author DataHub
 */
@Service
public class SqlSnapshotServiceImpl extends ServiceImpl<SqlSnapshotMapper, SqlSnapshot> implements SqlSnapshotService {

    @Override
    public void saveSnapshot(Long userId, SqlSnapshotDTO dto) {
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        SqlSnapshot snapshot = new SqlSnapshot();
        snapshot.setUserId(userId);
        snapshot.setName(dto.getName());
        snapshot.setSqlText(dto.getSqlText());
        snapshot.setDescription(dto.getDescription());
        if (dto.getId() != null) {
            snapshot.setId(dto.getId());
            this.updateById(snapshot);
        } else {
            this.save(snapshot);
        }
    }

    @Override
    public IPage<SqlSnapshot> page(long pageNum, long pageSize, Long userId, String name) {
        Page<SqlSnapshot> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SqlSnapshot> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SqlSnapshot::getUserId, userId);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(SqlSnapshot::getName, name);
        }
        wrapper.orderByDesc(SqlSnapshot::getCreateTime);
        return this.page(page, wrapper);
    }
}
