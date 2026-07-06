package com.dataphub.sqlstudio.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.sqlstudio.dto.SqlSnapshotDTO;
import com.dataphub.sqlstudio.entity.SqlSnapshot;

/**
 * SQL 快照服务
 *
 * @author DataHub
 */
public interface SqlSnapshotService extends IService<SqlSnapshot> {

    /**
     * 保存（新增或修改）
     */
    void saveSnapshot(Long userId, SqlSnapshotDTO dto);

    /**
     * 分页查询当前用户的快照
     */
    IPage<SqlSnapshot> page(long pageNum, long pageSize, Long userId, String name);
}
