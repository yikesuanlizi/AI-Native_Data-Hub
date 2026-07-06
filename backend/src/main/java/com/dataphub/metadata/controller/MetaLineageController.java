package com.dataphub.metadata.controller;

import com.dataphub.common.R;
import com.dataphub.metadata.entity.MetaLineage;
import com.dataphub.metadata.service.MetaLineageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 元数据血缘 Controller
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/metadata/lineage")
@RequiredArgsConstructor
public class MetaLineageController {

    private final MetaLineageService metaLineageService;

    /**
     * 查询直接上游血缘（一层）
     */
    @GetMapping("/upstream")
    public R<List<MetaLineage>> upstream(
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        return R.ok(metaLineageService.listUpstream(targetType, targetId));
    }

    /**
     * 查询直接下游血缘（一层）
     */
    @GetMapping("/downstream")
    public R<List<MetaLineage>> downstream(
            @RequestParam String sourceType,
            @RequestParam Long sourceId) {
        return R.ok(metaLineageService.listDownstream(sourceType, sourceId));
    }

    /**
     * 递归查询全部上游血缘（多层追溯到根），默认最大深度 10
     */
    @GetMapping("/upstream/deep")
    public R<List<MetaLineage>> upstreamDeep(
            @RequestParam String targetType,
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "10") int maxDepth) {
        return R.ok(metaLineageService.listUpstreamDeep(targetType, targetId, maxDepth));
    }

    /**
     * 递归查询全部下游血缘（多层展开到叶子），默认最大深度 10
     */
    @GetMapping("/downstream/deep")
    public R<List<MetaLineage>> downstreamDeep(
            @RequestParam String sourceType,
            @RequestParam Long sourceId,
            @RequestParam(defaultValue = "10") int maxDepth) {
        return R.ok(metaLineageService.listDownstreamDeep(sourceType, sourceId, maxDepth));
    }

    /**
     * 保存一条血缘关系
     */
    @PostMapping
    public R<Void> save(@RequestBody MetaLineage lineage) {
        metaLineageService.saveLineage(lineage);
        return R.ok();
    }

    /**
     * 删除指定源的下游血缘（重置血缘时调用）
     */
    @DeleteMapping("/by-source")
    public R<Void> deleteBySource(
            @RequestParam String sourceType,
            @RequestParam Long sourceId) {
        metaLineageService.deleteBySource(sourceType, sourceId);
        return R.ok();
    }

    /**
     * 删除指定目标的上游血缘
     */
    @DeleteMapping("/by-target")
    public R<Void> deleteByTarget(
            @RequestParam String targetType,
            @RequestParam Long targetId) {
        metaLineageService.deleteByTarget(targetType, targetId);
        return R.ok();
    }

}
