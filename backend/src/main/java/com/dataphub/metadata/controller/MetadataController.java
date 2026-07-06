package com.dataphub.metadata.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.metadata.entity.MetaColumn;
import com.dataphub.metadata.entity.MetaTable;
import com.dataphub.metadata.service.MetadataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metadata")
@RequiredArgsConstructor
public class MetadataController {

    private final MetadataService metadataService;

    @GetMapping("/tables")
    public R<PageResult<MetaTable>> tables(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) Long datasourceId,
            @RequestParam(required = false) String keyword) {
        PageResult<MetaTable> result = metadataService.listTables(pageNum, pageSize, datasourceId, keyword);
        return R.ok(result);
    }

    @GetMapping("/tables/{id}")
    public R<MetaTable> tableDetail(@PathVariable Long id) {
        MetaTable table = metadataService.getTable(id);
        return R.ok(table);
    }

    @GetMapping("/tables/{id}/columns")
    public R<List<MetaColumn>> tableColumns(@PathVariable Long id) {
        List<MetaColumn> columns = metadataService.listColumns(id);
        return R.ok(columns);
    }

    @GetMapping("/columns")
    public R<List<MetaColumn>> columns(
            @RequestParam Long datasourceId,
            @RequestParam String tableName) {
        List<MetaColumn> columns = metadataService.listColumnsByTable(datasourceId, tableName);
        return R.ok(columns);
    }

    @PostMapping("/sync")
    public R<Void> sync(@RequestParam Long datasourceId) {
        metadataService.syncMetadata(datasourceId);
        return R.ok();
    }

    @PutMapping("/tables")
    public R<Void> updateTable(@RequestBody MetaTable table) {
        metadataService.updateTable(table);
        return R.ok();
    }

    @PutMapping("/columns")
    public R<Void> updateColumn(@RequestBody MetaColumn column) {
        metadataService.updateColumn(column);
        return R.ok();
    }

}
