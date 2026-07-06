package com.dataphub.etl.controller;

import com.dataphub.common.R;
import com.dataphub.etl.entity.EtlNode;
import com.dataphub.etl.service.EtlNodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ETL 节点控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/etl/node")
@RequiredArgsConstructor
public class EtlNodeController {

    private final EtlNodeService etlNodeService;

    @GetMapping("/pipeline/{pipelineId}")
    public R<List<EtlNode>> listByPipeline(@PathVariable Long pipelineId) {
        return R.ok(etlNodeService.listByPipeline(pipelineId));
    }

    @GetMapping("/{id}")
    public R<EtlNode> detail(@PathVariable Long id) {
        return R.ok(etlNodeService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody EtlNode node) {
        etlNodeService.create(node);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody EtlNode node) {
        etlNodeService.update(node);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        etlNodeService.delete(id);
        return R.ok();
    }

    @PostMapping("/pipeline/{pipelineId}/save")
    public R<Void> saveNodes(@PathVariable Long pipelineId, @RequestBody List<EtlNode> nodes) {
        etlNodeService.saveNodes(pipelineId, nodes);
        return R.ok();
    }

}
