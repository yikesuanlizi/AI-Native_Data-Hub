package com.dataphub.warehouse.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.warehouse.entity.WhDdlHistory;
import com.dataphub.warehouse.service.WhDdlHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DDL 执行历史控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/warehouse/ddl-history")
@RequiredArgsConstructor
public class WhDdlHistoryController {

    private final WhDdlHistoryService whDdlHistoryService;

    @GetMapping("/page")
    public R<PageResult<WhDdlHistory>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String tableName) {
        return R.ok(whDdlHistoryService.page(pageNum, pageSize, tableName));
    }

    @GetMapping("/model/{modelId}")
    public R<List<WhDdlHistory>> listByModel(@PathVariable Long modelId) {
        return R.ok(whDdlHistoryService.listByModel(modelId));
    }

}
