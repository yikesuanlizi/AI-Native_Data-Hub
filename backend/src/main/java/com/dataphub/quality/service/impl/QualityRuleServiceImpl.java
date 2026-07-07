package com.dataphub.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.quality.entity.QualityRule;
import com.dataphub.quality.mapper.QualityRuleMapper;
import com.dataphub.quality.service.QualityRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 质量规则服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityRuleServiceImpl extends ServiceImpl<QualityRuleMapper, QualityRule> implements QualityRuleService {

    private static final Map<String, Set<String>> CATEGORY_TYPE_MAPPING = Map.of(
            "completeness", Set.of("NOT_NULL"),
            "uniqueness", Set.of("UNIQUE"),
            "accuracy", Set.of("RANGE", "NOT_NEGATIVE"),
            "consistency", Set.of("FK"),
            "timeliness", Set.of(),
            "validity", Set.of("REGEXP", "ENUM")
    );

    @Override
    public PageResult<QualityRule> list(int pageNum, int pageSize, String keyword, String ruleType, String severity) {
        LambdaQueryWrapper<QualityRule> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(QualityRule::getRuleName, keyword)
                    .or().like(QualityRule::getRuleCode, keyword));
        }
        if (StringUtils.hasText(ruleType)) {
            Set<String> typeSet = CATEGORY_TYPE_MAPPING.get(ruleType.toLowerCase());
            if (typeSet != null) {
                if (!typeSet.isEmpty()) {
                    wrapper.in(QualityRule::getRuleType, typeSet);
                } else {
                    wrapper.eq(QualityRule::getRuleType, "_____not_exist_____");
                }
            } else {
                wrapper.eq(QualityRule::getRuleType, ruleType);
            }
        }
        if (StringUtils.hasText(severity)) {
            wrapper.eq(QualityRule::getSeverity, severity);
        }
        wrapper.orderByDesc(QualityRule::getCreateTime);

        Page<QualityRule> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public QualityRule getById(Long id) {
        QualityRule rule = baseMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量规则不存在");
        }
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(QualityRule rule) {
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        baseMapper.insert(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(QualityRule rule) {
        QualityRule existing = baseMapper.selectById(rule.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量规则不存在");
        }
        baseMapper.updateById(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        QualityRule existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量规则不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<QualityRule> listByType(String ruleType) {
        LambdaQueryWrapper<QualityRule> wrapper = new LambdaQueryWrapper<QualityRule>()
                .eq(QualityRule::getRuleType, ruleType)
                .eq(QualityRule::getStatus, 1)
                .orderByDesc(QualityRule::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<QualityRule> listByTable(String tableName) {
        LambdaQueryWrapper<QualityRule> wrapper = new LambdaQueryWrapper<QualityRule>()
                .eq(QualityRule::getTableName, tableName)
                .eq(QualityRule::getStatus, 1)
                .orderByDesc(QualityRule::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

}
