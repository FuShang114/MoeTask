package com.meotask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meotask.model.MiddlewareConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 中间件配置 Mapper
 */
@Mapper
public interface MiddlewareConfigMapper extends BaseMapper<MiddlewareConfig> {

    @Select("SELECT * FROM middleware_configs WHERE config_key = #{configKey} LIMIT 1")
    MiddlewareConfig selectByConfigKey(String configKey);

    @Select("SELECT MAX(updated_at) FROM middleware_configs")
    LocalDateTime selectMaxUpdatedAt();
}





