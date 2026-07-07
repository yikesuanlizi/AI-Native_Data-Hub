package com.dataphub.quality.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.vo.QualityTaskLogVO;

import java.util.List;

/**
 * 质量任务执行日志服务
 *
 * @author DataHub
 */
public interface QualityTaskLogService extends IService<QualityTaskLog> {

    /**
     * 分页查询执行日志
     */
    PageResult<QualityTaskLogVO> page(int pageNum, int pageSize, String ruleName, Integer result);

    /**
     * 按任务查询日志
     */
    List<QualityTaskLog> listByTask(Long taskId);

    /**
     * 按规则查询日志
     */
    List<QualityTaskLog> listByRule(Long ruleId);

    /**
     * 保存日志
     */
    void saveLog(QualityTaskLog log);

}
