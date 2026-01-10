package com.meotask.controller;

import com.meotask.service.MiddlewareConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统级只读配置接口（提供给 Agent 等内部组件读取中间件配置）
 */
@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5176"})
@RequiredArgsConstructor
public class SystemConfigController {

    private final MiddlewareConfigService middlewareConfigService;

    /**
     * 获取全部中间件配置
     */
    @GetMapping("/middleware-configs")
    public ResponseEntity<Map<String, String>> getAllMiddlewareConfigs() {
        Map<String, String> configs = middlewareConfigService.getAllConfigs();
        return ResponseEntity.ok(configs);
    }

    /**
     * 获取某个配置项的值，例如 milvus.uri
     */
    @GetMapping("/middleware-configs/{configKey}")
    public ResponseEntity<String> getMiddlewareConfig(@PathVariable String configKey) {
        String value = middlewareConfigService.getConfigValue(configKey);
        return ResponseEntity.ok(value);
    }
}





