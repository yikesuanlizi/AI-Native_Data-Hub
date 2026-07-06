package com.dataphub.sqlstudio.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.sqlstudio.dto.SqlExecuteResult;
import com.dataphub.sqlstudio.entity.SqlHistory;
import com.dataphub.sqlstudio.service.SqlStudioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sql-studio")
@RequiredArgsConstructor
public class SqlStudioController {

    private final SqlStudioService sqlStudioService;

    @PostMapping("/execute")
    public R<SqlExecuteResult> execute(
            @RequestParam Long datasourceId,
            @RequestBody String sql,
            @RequestParam(defaultValue = "1000") Integer limit) {
        SqlExecuteResult result = sqlStudioService.execute(datasourceId, sql, limit);
        return R.ok(result);
    }

    @GetMapping("/history")
    public R<PageResult<SqlHistory>> history(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) Long datasourceId,
            @RequestParam(required = false) String sqlType) {
        PageResult<SqlHistory> result = sqlStudioService.history(pageNum, pageSize, datasourceId, sqlType);
        return R.ok(result);
    }

    @GetMapping("/history/{id}")
    public R<SqlHistory> historyDetail(@PathVariable Long id) {
        SqlHistory history = sqlStudioService.getHistory(id);
        return R.ok(history);
    }

    @DeleteMapping("/history/{id}")
    public R<Void> deleteHistory(@PathVariable Long id) {
        sqlStudioService.deleteHistory(id);
        return R.ok();
    }

    @GetMapping("/tables")
    public R<List<Map<String, Object>>> tables(
            @RequestParam Long datasourceId,
            @RequestParam(required = false) String schemaName) {
        List<Map<String, Object>> tables = sqlStudioService.getTables(datasourceId, schemaName);
        return R.ok(tables);
    }

    @GetMapping("/columns")
    public R<List<Map<String, Object>>> columns(
            @RequestParam Long datasourceId,
            @RequestParam String tableName,
            @RequestParam(required = false) String schemaName) {
        List<Map<String, Object>> columns = sqlStudioService.getColumns(datasourceId, tableName, schemaName);
        return R.ok(columns);
    }

}
