package com.meotask.service;

import java.util.Map;

/**
 * 中间件配置服务（提供统一的获取入口，内部使用本地+Redis 二级缓存）
 */
public interface MiddlewareConfigService {

    /**
     * 获取某个配置项的值，例如 milvus.uri / nacos.server-addr 等
     */
    String getConfigValue(String configKey);

    /**
     * 获取全部配置项（key -> value）
     */
    Map<String, String> getAllConfigs();
}




