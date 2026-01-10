package com.meotask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meotask.model.VectorizationMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 向量化本地消息表 Mapper
 */
@Mapper
public interface VectorizationMessageMapper extends BaseMapper<VectorizationMessage> {

    /**
     * 查询需要重试发送的消息（未超过最大重试次数）
     */
    @Select("SELECT * FROM vectorization_messages " +
            "WHERE status IN ('SENT','RETRYING') AND retry_count < #{maxRetry}")
    List<VectorizationMessage> selectNeedRetry(int maxRetry);

    /**
     * 查询超过最大重试次数但尚未标记为 FAILED 的消息
     */
    @Select("SELECT * FROM vectorization_messages " +
            "WHERE status IN ('SENT','RETRYING') AND retry_count >= #{maxRetry}")
    List<VectorizationMessage> selectOverMaxRetry(int maxRetry);
}


