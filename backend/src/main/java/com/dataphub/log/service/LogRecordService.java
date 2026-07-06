package com.dataphub.log.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.log.entity.LogRecord;
import com.dataphub.log.vo.LogStatisticsVO;

import java.io.OutputStream;
import java.util.List;

/**
 * 日志记录服务
 *
 * @author DataHub
 */
public interface LogRecordService extends IService<LogRecord> {

    /**
     * 分页查询日志
     *
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @param logType     日志类型（可选）
     * @param moduleName  模块名（可选）
     * @param username    用户名（可选，模糊匹配）
     */
    PageResult<LogRecord> list(int pageNum, int pageSize, String logType, String moduleName, String username);

    /**
     * 根据ID查询日志详情
     */
    LogRecord getById(Long id);

    /**
     * 保存日志
     */
    void saveLog(LogRecord logRecord);

    /**
     * 按日志类型查询
     */
    List<LogRecord> listByType(String logType);

    /**
     * 按用户查询
     */
    List<LogRecord> listByUser(Long userId);

    /**
     * 按模块查询
     */
    List<LogRecord> listByModule(String moduleName);

    /**
     * 日志统计（最近 N 天）
     */
    LogStatisticsVO statistics(int days);

    /**
     * 清理 N 天前的历史日志
     *
     * @return 清理记录数
     */
    int clean(int days);

    /**
     * 导出日志为 Excel（Phase 7.5）
     *
     * @param outputStream 输出流
     * @param logType      日志类型过滤
     * @param moduleName   模块名过滤
     * @param username     用户名过滤
     * @param maxRows      最大导出行数（防止 OOM）
     */
    void export(OutputStream outputStream, String logType, String moduleName, String username, int maxRows);

}
