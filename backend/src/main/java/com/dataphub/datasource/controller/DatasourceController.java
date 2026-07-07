package com.dataphub.datasource.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.datasource.connector.DataSourceCategory;
import com.dataphub.datasource.connector.HealthStatus;
import com.dataphub.datasource.connector.PreviewData;
import com.dataphub.datasource.connector.SchemaInfo;
import com.dataphub.datasource.connector.TableMeta;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.service.DatasourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/datasource")
@RequiredArgsConstructor
public class DatasourceController {

    private final DatasourceService datasourceService;

    @GetMapping("/page")
    public R<PageResult<DataSource>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sourceType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        PageResult<DataSource> result = datasourceService.list(pageNum, pageSize, keyword, sourceType, category, status);
        return R.ok(result);
    }

    @GetMapping("/list")
    public R<List<DataSource>> list() {
        List<DataSource> list = datasourceService.listAll();
        return R.ok(list);
    }

    @GetMapping("/{id}")
    public R<DataSource> detail(@PathVariable Long id) {
        DataSource ds = datasourceService.getDetailById(id);
        return R.ok(ds);
    }

    @PostMapping
    public R<Void> create(@RequestBody DataSource dataSource) {
        datasourceService.create(dataSource);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody DataSource dataSource) {
        datasourceService.update(dataSource);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        datasourceService.delete(id);
        return R.ok();
    }

    @PostMapping("/test")
    public R<Boolean> testConnection(@RequestBody DataSource dataSource) {
        boolean result = datasourceService.testConnection(dataSource);
        return R.ok(result);
    }

    // ===================== Connector 体系新增端点 =====================

    /**
     * 获取 10 大分类及其支持的 sourceType 列表。
     */
    @GetMapping("/categories")
    public R<Map<DataSourceCategory, List<String>>> categories() {
        return R.ok(datasourceService.getCategoryMapping());
    }

    /**
     * 扫描 Schema（触发一次完整扫描）。
     */
    @PostMapping("/{id}/scan")
    public R<List<SchemaInfo>> scan(@PathVariable Long id) {
        return R.ok(datasourceService.scanSchemas(id));
    }

    /**
     * 获取 Schema 列表。
     */
    @GetMapping("/{id}/schemas")
    public R<List<SchemaInfo>> schemas(@PathVariable Long id) {
        return R.ok(datasourceService.scanSchemas(id));
    }

    /**
     * 获取表 / 集合 / 索引列表。
     */
    @GetMapping("/{id}/tables")
    public R<List<TableMeta>> tables(
            @PathVariable Long id,
            @RequestParam(required = false) String schema) {
        return R.ok(datasourceService.scanTables(id, schema));
    }

    /**
     * 预览数据。
     */
    @GetMapping("/{id}/preview")
    public R<PreviewData> preview(
            @PathVariable Long id,
            @RequestParam(required = false) String schema,
            @RequestParam String table,
            @RequestParam(defaultValue = "10") int limit) {
        return R.ok(datasourceService.preview(id, schema, table, limit));
    }

    /**
     * 健康检查。
     */
    @GetMapping("/{id}/health")
    public R<HealthStatus> health(@PathVariable Long id) {
        return R.ok(datasourceService.health(id));
    }

}

