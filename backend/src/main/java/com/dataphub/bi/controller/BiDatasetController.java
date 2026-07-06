package com.dataphub.bi.controller;

import com.dataphub.bi.entity.BiDataset;
import com.dataphub.bi.service.BiDatasetService;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * BI 数据集控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/bi/dataset")
@RequiredArgsConstructor
public class BiDatasetController {

    private final BiDatasetService biDatasetService;

    @GetMapping("/page")
    public R<PageResult<BiDataset>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String datasetType,
            @RequestParam(required = false) Long datasourceId) {
        PageResult<BiDataset> result = biDatasetService.list(pageNum, pageSize, keyword, datasetType, datasourceId);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<BiDataset> detail(@PathVariable Long id) {
        return R.ok(biDatasetService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody BiDataset dataset) {
        biDatasetService.create(dataset);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody BiDataset dataset) {
        biDatasetService.update(dataset);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        biDatasetService.delete(id);
        return R.ok();
    }

    /**
     * 预览数据集数据
     * <p>
     * 通过 JDBC 实际执行 query_sql，返回前 N 行数据（JSON 字符串）。
     * 结构：{"columns": [...], "rows": [...], "total": N, "truncated": bool, "costMs": long}
     */
    @GetMapping("/preview/{id}")
    public R<String> preview(@PathVariable Long id) {
        return R.ok(biDatasetService.preview(id));
    }

    /**
     * 获取数据集字段 schema
     */
    @GetMapping("/schema/{id}")
    public R<String> schema(@PathVariable Long id) {
        return R.ok(biDatasetService.getSchema(id));
    }

}
