package com.meotask.job;

import com.meotask.config.RabbitMQConfig;
import com.meotask.mapper.UploadFileMapper;
import com.meotask.mapper.VectorizationMessageMapper;
import com.meotask.model.UploadFile;
import com.meotask.model.VectorizationMessage;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定期扫描未完成向量化的任务，重发 MQ 消息。
 */
@Component
public class VectorizationRetryJob {

    private static final Logger log = LoggerFactory.getLogger(VectorizationRetryJob.class);
    private static final int MAX_RETRY = 3;

    private final VectorizationMessageMapper vectorizationMessageMapper;
    private final UploadFileMapper uploadFileMapper;
    private final RabbitTemplate rabbitTemplate;

    public VectorizationRetryJob(VectorizationMessageMapper vectorizationMessageMapper,
                                 UploadFileMapper uploadFileMapper,
                                 RabbitTemplate rabbitTemplate) {
        this.vectorizationMessageMapper = vectorizationMessageMapper;
        this.uploadFileMapper = uploadFileMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * XXL-JOB 任务入口，在控制台中配置调度（例如每5分钟一次）。
     */
    @XxlJob("vectorizationRetryJobHandler")
    public void execute() {
        // 1. 重试未超过最大次数的消息
        List<VectorizationMessage> needRetry = vectorizationMessageMapper.selectNeedRetry(MAX_RETRY);
        for (VectorizationMessage msg : needRetry) {
            try {
                rabbitTemplate.convertAndSend(RabbitMQConfig.KNOWLEDGE_FILE_QUEUE, String.valueOf(msg.getArticleId()));

                msg.setRetryCount(msg.getRetryCount() + 1);
                msg.setLastRetryTime(LocalDateTime.now());
                msg.setStatus("RETRYING");
                vectorizationMessageMapper.updateById(msg);

                log.info("重试发送向量化消息成功：messageId={}, articleId={}, retryCount={}",
                        msg.getId(), msg.getArticleId(), msg.getRetryCount());
            } catch (Exception e) {
                log.error("重试发送向量化消息失败：messageId={}, articleId={}", msg.getId(), msg.getArticleId(), e);
            }
        }

        // 2. 处理超过最大重试次数的消息：删除文件并标记为 FAILED
        List<VectorizationMessage> overMax = vectorizationMessageMapper.selectOverMaxRetry(MAX_RETRY);
        for (VectorizationMessage msg : overMax) {
            try {
                UploadFile uploadFile = uploadFileMapper.selectById(msg.getUploadFileId());
                if (uploadFile != null) {
                    File file = new File(uploadFile.getStoragePath());
                    if (file.exists() && file.isFile()) {
                        boolean deleted = file.delete();
                        log.warn("删除超过重试次数的上传文件：filePath={}, deleted={}", uploadFile.getStoragePath(), deleted);
                    }
                    uploadFile.setStatus("failed");
                    uploadFile.setVectorizationStatus("failed");
                    uploadFileMapper.updateById(uploadFile);
                }

                msg.setStatus("FAILED");
                msg.setLastRetryTime(LocalDateTime.now());
                vectorizationMessageMapper.updateById(msg);

                log.warn("向量化消息超过最大重试次数，标记为 FAILED：messageId={}, articleId={}",
                        msg.getId(), msg.getArticleId());
            } catch (Exception e) {
                log.error("处理超过最大重试次数的向量化消息失败：messageId={}, articleId={}",
                        msg.getId(), msg.getArticleId(), e);
            }
        }
    }
}


