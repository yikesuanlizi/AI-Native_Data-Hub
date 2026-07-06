package com.dataphub.knowledge.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.knowledge.entity.KnowledgeBusiness;
import com.dataphub.knowledge.service.KnowledgeBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 业务知识控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/knowledge/business")
@RequiredArgsConstructor
public class KnowledgeBusinessController {

    private final KnowledgeBusinessService knowledgeBusinessService;

    @GetMapping("/page")
    public R<PageResult<KnowledgeBusiness>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return R.ok(knowledgeBusinessService.list(pageNum, pageSize, keyword, category));
    }

    @GetMapping("/{id}")
    public R<KnowledgeBusiness> detail(@PathVariable Long id) {
        return R.ok(knowledgeBusinessService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody KnowledgeBusiness entity) {
        knowledgeBusinessService.create(entity);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody KnowledgeBusiness entity) {
        knowledgeBusinessService.update(entity);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        knowledgeBusinessService.delete(id);
        return R.ok();
    }

    @GetMapping("/category/{category}")
    public R<List<KnowledgeBusiness>> listByCategory(@PathVariable String category) {
        return R.ok(knowledgeBusinessService.listByCategory(category));
    }

    @GetMapping("/search")
    public R<List<KnowledgeBusiness>> search(@RequestParam String keyword) {
        return R.ok(knowledgeBusinessService.search(keyword));
    }

}
