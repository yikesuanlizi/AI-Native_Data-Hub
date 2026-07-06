package com.dataphub.common.controller;

import com.dataphub.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查接口
 *
 * @author DataHub
 */
@Tag(name = "健康检查", description = "服务健康检查")
@RestController
@RequestMapping("/health")
public class HealthController {

    @Operation(summary = "健康检查")
    @GetMapping
    public R<Map<String, Object>> health() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "datahub-backend");
        info.put("version", "1.0.0");
        info.put("status", "UP");
        info.put("jdk", System.getProperty("java.version"));
        info.put("virtualThread", "enabled");
        info.put("timestamp", System.currentTimeMillis());
        return R.ok(info);
    }
}
