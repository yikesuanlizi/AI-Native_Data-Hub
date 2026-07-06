package com.dataphub.knowledge.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.knowledge.entity.KnowledgeOperation;
import com.dataphub.knowledge.service.KnowledgeOperationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运维知识控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/knowledge/operation")
@RequiredArgsConstructor
public class KnowledgeOperationController {

    private final KnowledgeOperationService knowledgeOperationService;

    @GetMapping("/page")
    public R<PageResult<KnowledgeOperation>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String issueType) {
        return R.ok(knowledgeOperationService.list(pageNum, pageSize, keyword, issueType));
    }

    @GetMapping("/{id}")
    public R<KnowledgeOperation> detail(@PathVariable Long id) {
        KnowledgeOperation entity = knowledgeOperationService.getById(id);
        // 查看详情时浏览次数 +1
        knowledgeOperationService.incrementViewCount(id);
        return R.ok(entity);
    }

    @PostMapping
    public R<Void> create(@RequestBody KnowledgeOperation entity) {
        knowledgeOperationService.create(entity);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody KnowledgeOperation entity) {
        knowledgeOperationService.update(entity);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        knowledgeOperationService.delete(id);
        return R.ok();
    }

    @GetMapping("/issue-type/{issueType}")
    public R<List<KnowledgeOperation>> listByIssueType(@PathVariable String issueType) {
        return R.ok(knowledgeOperationService.listByIssueType(issueType));
    }

    @PostMapping("/{id}/view")
    public R<Void> incrementView(@PathVariable Long id) {
        knowledgeOperationService.incrementViewCount(id);
        return R.ok();
    }

}
