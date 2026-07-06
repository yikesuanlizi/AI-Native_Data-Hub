package com.dataphub.knowledge.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.knowledge.entity.KnowledgeSchema;
import com.dataphub.knowledge.service.KnowledgeSchemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Schema知识控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/knowledge/schema")
@RequiredArgsConstructor
public class KnowledgeSchemaController {

    private final KnowledgeSchemaService knowledgeSchemaService;

    @GetMapping("/page")
    public R<PageResult<KnowledgeSchema>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long datasourceId) {
        return R.ok(knowledgeSchemaService.list(pageNum, pageSize, keyword, datasourceId));
    }

    @GetMapping("/{id}")
    public R<KnowledgeSchema> detail(@PathVariable Long id) {
        return R.ok(knowledgeSchemaService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody KnowledgeSchema entity) {
        knowledgeSchemaService.create(entity);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody KnowledgeSchema entity) {
        knowledgeSchemaService.update(entity);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        knowledgeSchemaService.delete(id);
        return R.ok();
    }

    @GetMapping("/datasource/{datasourceId}")
    public R<List<KnowledgeSchema>> listByDatasource(@PathVariable Long datasourceId) {
        return R.ok(knowledgeSchemaService.listByDatasource(datasourceId));
    }

    @GetMapping("/table")
    public R<List<KnowledgeSchema>> listByTable(@RequestParam String tableName) {
        return R.ok(knowledgeSchemaService.listByTable(tableName));
    }

}
