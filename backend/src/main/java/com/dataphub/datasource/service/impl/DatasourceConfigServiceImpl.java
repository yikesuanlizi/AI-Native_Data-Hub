package com.dataphub.datasource.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.AesEncryptor;
import com.dataphub.datasource.dto.DatasourceConfigDTO;
import com.dataphub.datasource.dto.TestResultVO;
import com.dataphub.datasource.entity.DatasourceConfig;
import com.dataphub.datasource.mapper.DatasourceConfigMapper;
import com.dataphub.datasource.service.DatasourceConfigService;
import com.dataphub.datasource.service.DbConnectionTester;
import com.dataphub.datasource.service.DataSourceSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 数据源配置服务实现
 * <p>
 * 密码字段统一用 AesEncryptor 加密；查询返回前清空 password 字段
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DatasourceConfigServiceImpl extends ServiceImpl<DatasourceConfigMapper, DatasourceConfig> implements DatasourceConfigService {

    private final DbConnectionTester dbConnectionTester;
    private final DataSourceSyncService dataSourceSyncService;

    @Override
    public IPage<DatasourceConfig> page(long pageNum, long pageSize, String name, String dbType, Integer status) {
        Page<DatasourceConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DatasourceConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(DatasourceConfig::getDatasourceName, name);
        }
        if (StringUtils.hasText(dbType)) {
            wrapper.eq(DatasourceConfig::getDbType, dbType);
        }
        if (status != null) {
            wrapper.eq(DatasourceConfig::getStatus, status);
        }
        wrapper.orderByDesc(DatasourceConfig::getCreatedAt);
        IPage<DatasourceConfig> result = this.page(page, wrapper);
        // 脱敏
        result.getRecords().forEach(this::maskPassword);
        return result;
    }

    @Override
    public DatasourceConfig getDetail(Long id) {
        DatasourceConfig config = this.getById(id);
        if (config == null) {
            throw new BusinessException("数据源不存在");
        }
        maskPassword(config);
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(DatasourceConfigDTO dto) {
        // 校验名称在当前租户内唯一
        long count = this.count(new LambdaQueryWrapper<DatasourceConfig>()
                .eq(DatasourceConfig::getDatasourceName, dto.getDatasourceName()));
        if (count > 0) {
            throw new BusinessException("数据源名称已存在");
        }
        DatasourceConfig config = new DatasourceConfig();
        BeanUtils.copyProperties(dto, config);
        if (StringUtils.hasText(dto.getPassword())) {
            config.setPassword(AesEncryptor.encrypt(dto.getPassword()));
        }
        if (config.getStatus() == null) {
            config.setStatus(1);
        }
        this.save(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DatasourceConfigDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("数据源ID不能为空");
        }
        DatasourceConfig existing = this.getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("数据源不存在");
        }
        DatasourceConfig config = new DatasourceConfig();
        BeanUtils.copyProperties(dto, config);
        // 密码单独处理：DTO 中传了新密码则加密，否则保留原密码
        if (StringUtils.hasText(dto.getPassword())) {
            config.setPassword(AesEncryptor.encrypt(dto.getPassword()));
        } else {
            config.setPassword(existing.getPassword());
        }
        this.updateById(config);
    }

    @Override
    public TestResultVO testConnection(Long id) {
        DatasourceConfig config = getByIdWithPassword(id);
        String plainPwd = decryptPassword(config);
        return dbConnectionTester.test(config, plainPwd);
    }

    /**
     * 测试连接（不落库，前端表单填写时直接调用）
     */
    public TestResultVO testConnection(DatasourceConfigDTO dto) {
        DatasourceConfig config = new DatasourceConfig();
        BeanUtils.copyProperties(dto, config);
        return dbConnectionTester.test(config, dto.getPassword());
    }

    @Override
    public void syncMeta(Long id) {
        DatasourceConfig config = getByIdWithPassword(id);
        String plainPwd = decryptPassword(config);
        // 异步提交元数据同步任务（走 ragExecutor，扫描期间不再持有长事务/DB 连接）
        dataSourceSyncService.sync(config, plainPwd);
        // 更新最后同步时间（表示已提交同步任务，syncMeta 本身无 @Transactional，updateById 自动提交）
        DatasourceConfig update = new DatasourceConfig();
        update.setId(id);
        update.setLastSyncAt(LocalDateTime.now());
        this.updateById(update);
    }

    @Override
    public DatasourceConfig getByIdWithPassword(Long id) {
        DatasourceConfig config = this.getById(id);
        if (config == null) {
            throw new BusinessException("数据源不存在");
        }
        return config;
    }

    /**
     * 解密密码（无密码返回 null）
     */
    private String decryptPassword(DatasourceConfig config) {
        if (!StringUtils.hasText(config.getPassword())) {
            return null;
        }
        try {
            return AesEncryptor.decrypt(config.getPassword());
        } catch (Exception e) {
            throw new BusinessException("数据源密码解密失败", e);
        }
    }

    /**
     * 脱敏：清空 password 字段，避免返回前端
     */
    private void maskPassword(DatasourceConfig config) {
        if (config != null) {
            config.setPassword(null);
        }
    }
}
