package com.dataphub.datasource.service;

import com.dataphub.datasource.entity.DatasourceConfig;

/**
 * 数据源元数据同步服务
 * <p>
 * 通过 JDBC DatabaseMetaData 扫描目标库的库/表/字段，结果写入 meta_* 表
 *
 * @author DataHub
 */
public interface DataSourceSyncService {

    /**
     * 同步元数据
     *
     * @param config           数据源配置（含密文密码）
     * @param decryptedPassword 已解密的明文密码
     */
    void sync(DatasourceConfig config, String decryptedPassword);
}
