package com.dataphub.system.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.system.entity.AiModelConfig;
import com.dataphub.system.entity.AiModelProvider;
import com.dataphub.system.service.AiModelConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai-model")
@RequiredArgsConstructor
public class AiModelConfigController {

    private final AiModelConfigService aiModelConfigService;

    @GetMapping("/providers")
    public R<List<AiModelProvider>> providers() {
        return R.ok(aiModelConfigService.listProviders());
    }

    @GetMapping("/page")
    public R<PageResult<AiModelConfig>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String modelType) {
        PageResult<AiModelConfig> result = aiModelConfigService.list(pageNum, pageSize, provider, modelType);
        return R.ok(result);
    }

    @GetMapping("/list")
    public R<List<AiModelConfig>> list() {
        List<AiModelConfig> list = aiModelConfigService.listAvailable();
        return R.ok(list);
    }

    @GetMapping("/{id}")
    public R<AiModelConfig> detail(@PathVariable Long id) {
        AiModelConfig config = aiModelConfigService.getById(id);
        return R.ok(config);
    }

    @GetMapping("/default")
    public R<AiModelConfig> defaultModel() {
        AiModelConfig config = aiModelConfigService.getDefaultModel();
        return R.ok(config);
    }

    @PostMapping
    public R<Void> create(@RequestBody AiModelConfig config) {
        aiModelConfigService.create(config);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody AiModelConfig config) {
        aiModelConfigService.update(config);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        aiModelConfigService.delete(id);
        return R.ok();
    }

    @PostMapping("/test")
    public R<Map<String, Object>> testConnection(@RequestBody AiModelConfig config) {
        boolean success = aiModelConfigService.testConnection(config);
        return R.ok(Map.of("success", success, "message", success ? "连接成功" : "连接失败"));
    }

    @PostMapping("/{id}/default")
    public R<Void> setDefault(@PathVariable Long id) {
        aiModelConfigService.setDefault(id);
        return R.ok();
    }

    @PostMapping("/{id}/test")
    public R<Map<String, Object>> testById(@PathVariable Long id) {
        AiModelConfig config = aiModelConfigService.getById(id);
        boolean success = aiModelConfigService.testConnection(config);
        return R.ok(Map.of("success", success, "message", success ? "连接成功" : "连接失败"));
    }

}
