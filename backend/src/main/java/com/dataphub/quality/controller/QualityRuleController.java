package com.dataphub.quality.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.quality.entity.QualityRule;
import com.dataphub.quality.service.QualityRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质量规则控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/quality/rule")
@RequiredArgsConstructor
public class QualityRuleController {

    private final QualityRuleService qualityRuleService;

    @GetMapping("/page")
    public R<PageResult<QualityRule>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ruleType,
            @RequestParam(required = false) String severity) {
        PageResult<QualityRule> result = qualityRuleService.list(pageNum, pageSize, keyword, ruleType, severity);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<QualityRule> detail(@PathVariable Long id) {
        return R.ok(qualityRuleService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody QualityRule rule) {
        qualityRuleService.create(rule);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody QualityRule rule) {
        qualityRuleService.update(rule);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        qualityRuleService.delete(id);
        return R.ok();
    }

    @GetMapping("/type/{ruleType}")
    public R<List<QualityRule>> listByType(@PathVariable String ruleType) {
        return R.ok(qualityRuleService.listByType(ruleType));
    }

    @GetMapping("/table/{tableName}")
    public R<List<QualityRule>> listByTable(@PathVariable String tableName) {
        return R.ok(qualityRuleService.listByTable(tableName));
    }

}
