package com.dataphub.datasource.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.service.DatasourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
            @RequestParam(required = false) String sourceType) {
        PageResult<DataSource> result = datasourceService.list(pageNum, pageSize, keyword, sourceType);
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

}
