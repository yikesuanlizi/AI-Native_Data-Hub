package com.dataphub.datasource.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.datasource.dto.DatasourceConfigDTO;
import com.dataphub.datasource.dto.TestResultVO;
import com.dataphub.datasource.entity.DatasourceConfig;

/**
 * 数据源配置服务
 *
 * @author DataHub
 */
public interface DatasourceConfigService extends IService<DatasourceConfig> {

    /**
     * 分页查询（密码不返回）
     */
    IPage<DatasourceConfig> page(long pageNum, long pageSize, String name, String dbType, Integer status);

    /**
     * 获取详情（密码不返回）
     */
    DatasourceConfig getDetail(Long id);

    /**
     * 新增（密码 AES 加密）
     */
    void create(DatasourceConfigDTO dto);

    /**
     * 修改
     */
    void update(DatasourceConfigDTO dto);

    /**
     * 测试连接
     */
    TestResultVO testConnection(Long id);

    /**
     * 同步元数据
     */
    void syncMeta(Long id);

    /**
     * 获取数据源并解密密码（供内部服务使用）
     */
    DatasourceConfig getByIdWithPassword(Long id);
}
