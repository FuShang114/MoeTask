package com.meotask.service;

import com.meotask.dto.UploadFileDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

public interface UploadService {
    /**
     * 初始化文件上传
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @param fileType 文件类型
     * @param fileHash 文件哈希值
     * @param chunkSize 分片大小
     * @param taskId 关联的任务ID（可为空）
     * @return 文件上传信息
     */
    UploadFileDTO initUpload(String fileName, Long fileSize, String fileType, String fileHash, Integer chunkSize, Long taskId);

    /**
     * 检测是否存在重复文件
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @param fileHash 文件哈希值
     * @return 已存在的文件信息，如果不存在返回 null
     */
    UploadFileDTO checkDuplicate(String fileName, Long fileSize, String fileHash);

    /**
     * 上传分片
     * @param fileIdentifier 文件唯一标识
     * @param chunkIndex 分片索引
     * @param chunkData 分片数据
     * @return 是否上传成功
     */
    boolean uploadChunk(String fileIdentifier, Integer chunkIndex, MultipartFile chunkData);

    /**
     * 完成文件上传
     * @param fileIdentifier 文件唯一标识
     * @return 合并后的文件信息
     */
    UploadFileDTO completeUpload(String fileIdentifier);

    /**
     * 获取已上传的分片列表
     * @param fileIdentifier 文件唯一标识
     * @return 已上传分片索引集合
     */
    Set<Integer> getUploadedChunks(String fileIdentifier);

    /**
     * 检查文件上传状态
     * @param fileIdentifier 文件唯一标识
     * @return 文件上传状态
     */
    UploadFileDTO checkUploadStatus(String fileIdentifier);

    /**
     * 根据文章ID更新关联上传文件的向量化状态。
     *
     * @param articleId 文章ID
     * @param status    向量化状态（例如：chunking/vectorizing/success/chunk_failed/vector_failed）
     */
    void updateVectorizationStatusByArticleId(Long articleId, String status);
}