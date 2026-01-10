package com.meotask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meotask.dto.ArticleDTO;
import com.meotask.dto.UploadFileDTO;
import com.meotask.mapper.UploadFileMapper;
import com.meotask.mapper.VectorizationMessageMapper;
import com.meotask.model.UploadFile;
import com.meotask.model.VectorizationMessage;
import com.meotask.service.ArticleService;
import com.meotask.service.RabbitMQService;
import com.meotask.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.sql.Timestamp;

/**
 * 文件上传服务实现类
 */
@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {
    
    private final UploadFileMapper uploadFileMapper;
    private final VectorizationMessageMapper vectorizationMessageMapper;
    private final RabbitMQService rabbitMQService;
    private final ArticleService articleService;
    
    private static final String UPLOAD_DIR = "D:/meotaskFile/";
    private static final String CHUNKS_SUBDIR = "chunks/";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy/MM/dd/");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadFileDTO initUpload(String fileName, Long fileSize, String fileType, String fileHash, Integer chunkSize, Long taskId) {
        // 后端白名单校验：仅允许上传存储文本的文件
        if (!isAllowedTextFile(fileName, fileType)) {
            throw new IllegalArgumentException("仅支持上传文本类文件（如 .txt/.md/.markdown/.pdf 等）");
        }

        String fileIdentifier = UUID.randomUUID().toString();
        Integer totalChunks = (int) Math.ceil((double) fileSize / chunkSize);
        
        // 生成按时间归档的存储路径
        String datePath = DATE_FORMAT.format(new Date());
        
        UploadFile uploadFile = UploadFile.builder()
                .fileIdentifier(fileIdentifier)
                .fileName(fileName)
                .fileType(fileType)
                .fileSize(fileSize)
                .fileHash(fileHash)
                .totalChunks(totalChunks)
                .uploadedChunks(0)
                .isCompleted(false)
                .storagePath(UPLOAD_DIR + datePath + fileIdentifier + "_" + fileName)
                .taskId(taskId)
                .status("uploaded")
                .vectorizationStatus("pending")
                .build();

        // 创建存储目录
        Path uploadPath = Paths.get(UPLOAD_DIR + datePath + CHUNKS_SUBDIR + fileIdentifier + "/");
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传目录", e);
        }

        uploadFileMapper.insert(uploadFile);
        return convertToDTO(uploadFile);
    }

    @Override
    public UploadFileDTO checkDuplicate(String fileName, Long fileSize, String fileHash) {
        UploadFile uploadFile = uploadFileMapper.selectByFileNameAndFileSizeAndFileHash(fileName, fileSize, fileHash);
        return uploadFile != null ? convertToDTO(uploadFile) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean uploadChunk(String fileIdentifier, Integer chunkIndex, MultipartFile chunkData) {
        UploadFile uploadFile = uploadFileMapper.selectByFileIdentifier(fileIdentifier);
        if (uploadFile == null) {
            return false;
        }

        if (chunkIndex < 0 || chunkIndex >= uploadFile.getTotalChunks()) {
            return false;
        }

        try {
            // 生成按时间归档的分片存储路径
            Date dateForPath = uploadFile.getCreateTime() != null
                    ? Timestamp.valueOf(uploadFile.getCreateTime())
                    : new Date();
            String datePath = DATE_FORMAT.format(dateForPath);
            String chunkDir = UPLOAD_DIR + datePath + CHUNKS_SUBDIR + fileIdentifier + "/";
            File chunkFile = new File(chunkDir + "chunk_" + chunkIndex);
            chunkData.transferTo(chunkFile);

            // 更新已上传分片数
            uploadFile.setUploadedChunks(uploadFile.getUploadedChunks() + 1);
            uploadFileMapper.updateById(uploadFile);

            return true;
        } catch (IOException e) {
            throw new RuntimeException("分片上传失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadFileDTO completeUpload(String fileIdentifier) {
        UploadFile uploadFile = uploadFileMapper.selectByFileIdentifier(fileIdentifier);
        if (uploadFile == null) {
            throw new RuntimeException("文件不存在");
        }

        // 合并文件
        try {
            File mergedFile = new File(uploadFile.getStoragePath());
            File parentDir = mergedFile.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }

            // 获取分片目录
            Date dateForPath = uploadFile.getCreateTime() != null
                    ? Timestamp.valueOf(uploadFile.getCreateTime())
                    : new Date();
            String datePath = DATE_FORMAT.format(dateForPath);
            String chunkDir = UPLOAD_DIR + datePath + CHUNKS_SUBDIR + fileIdentifier + "/";

            try (FileOutputStream fos = new FileOutputStream(mergedFile);
                 BufferedOutputStream bos = new BufferedOutputStream(fos)) {

                for (int i = 0; i < uploadFile.getTotalChunks(); i++) {
                    File chunkFile = new File(chunkDir + "chunk_" + i);
                    byte[] chunkData = Files.readAllBytes(chunkFile.toPath());
                    bos.write(chunkData);
                    // 删除分片文件
                    chunkFile.delete();
                }
            }

            // 删除分片目录
            File chunkDirectory = new File(chunkDir);
            chunkDirectory.delete();

            // 更新文件状态
            uploadFile.setIsCompleted(true);
            uploadFile.setUploadedChunks(uploadFile.getTotalChunks());
            uploadFile.setStatus("converting");
            uploadFile.setVectorizationStatus("pending");
            uploadFileMapper.updateById(uploadFile);

            // 文件转文章：根据任务ID与文件内容创建文章
            if (uploadFile.getTaskId() != null) {
                ArticleDTO articleDTO = convertFileToArticle(uploadFile);
                // 记录生成的文章ID
                uploadFile.setArticleId(articleDTO.getId());
                uploadFile.setStatus("converted");
                uploadFileMapper.updateById(uploadFile);

                // 将文章ID发送到 RabbitMQ，触发后续向量化流程，并记录本地消息
                rabbitMQService.sendKnowledgeFileMessage(articleDTO.getId(), uploadFile.getId());
            }

        } catch (IOException e) {
            throw new RuntimeException("文件合并失败", e);
        }

        return convertToDTO(uploadFile);
    }

    @Override
    public Set<Integer> getUploadedChunks(String fileIdentifier) {
        UploadFile uploadFile = uploadFileMapper.selectByFileIdentifier(fileIdentifier);
        if (uploadFile == null) {
            return Collections.emptySet();
        }

        Set<Integer> uploadedChunks = new HashSet<>();
        Date dateForPath = uploadFile.getCreateTime() != null
                ? Timestamp.valueOf(uploadFile.getCreateTime())
                : new Date();
        String datePath = DATE_FORMAT.format(dateForPath);
        String chunkDir = UPLOAD_DIR + datePath + CHUNKS_SUBDIR + fileIdentifier + "/";
        File dir = new File(chunkDir);
        if (dir.exists() && dir.isDirectory()) {
            File[] chunkFiles = dir.listFiles();
            if (chunkFiles != null) {
                for (File file : chunkFiles) {
                    if (file.getName().startsWith("chunk_")) {
                        String chunkIndexStr = file.getName().substring("chunk_".length());
                        uploadedChunks.add(Integer.parseInt(chunkIndexStr));
                    }
                }
            }
        }

        return uploadedChunks;
    }

    @Override
    public UploadFileDTO checkUploadStatus(String fileIdentifier) {
        UploadFile uploadFile = uploadFileMapper.selectByFileIdentifier(fileIdentifier);
        return uploadFile != null ? convertToDTO(uploadFile) : null;
    }

    @Override
    public void updateVectorizationStatusByArticleId(Long articleId, String status) {
        if (articleId == null || status == null) {
            return;
        }

        // 1. 更新 UploadFile 向量化状态（按文章ID关联）
        QueryWrapper<UploadFile> fileQuery = new QueryWrapper<>();
        fileQuery.eq("article_id", articleId).last("LIMIT 1");
        UploadFile uploadFile = uploadFileMapper.selectOne(fileQuery);
        if (uploadFile != null) {
            uploadFile.setVectorizationStatus(status);
            uploadFileMapper.updateById(uploadFile);
        }

        // 2. 同步更新文章表中的向量化状态，供前端与删除流程使用
        try {
            ArticleDTO article = articleService.getArticleById(articleId);
            if (article != null) {
                article.setVectorizationStatus(status);
                articleService.updateArticle(articleId, article);
            }
        } catch (Exception e) {
            // 这里的失败不影响消息消费，仅记录日志
            System.err.println("更新 Article.vectorizationStatus 失败, articleId=" + articleId + ", status=" + status + ", err=" + e.getMessage());
        }

        // 3. 更新本地向量化消息表的状态，避免继续被重试任务扫描
        QueryWrapper<VectorizationMessage> msgQuery = new QueryWrapper<>();
        msgQuery.eq("article_id", articleId);
        List<VectorizationMessage> messages = vectorizationMessageMapper.selectList(msgQuery);
        for (VectorizationMessage msg : messages) {
            String lower = status.toLowerCase(Locale.ROOT);
            if ("success".equals(lower)) {
                msg.setStatus("SUCCESS");
            } else if (lower.contains("failed") || "failed".equals(lower)) {
                msg.setStatus("FAILED");
            } else if (lower.contains("chunking") || lower.contains("vectorizing") || "processing".equals(lower)) {
                // 向量化进行中，标记为 PROCESSING，避免被重试任务重复投递
                msg.setStatus("PROCESSING");
            }
            vectorizationMessageMapper.updateById(msg);
        }
    }

    /**
     * 文本类文件白名单校验：仅允许常见可存储纯文本的格式
     */
    private boolean isAllowedTextFile(String fileName, String fileType) {
        String lowerName = fileName == null ? "" : fileName.toLowerCase();
        if (lowerName.endsWith(".txt") || lowerName.endsWith(".md") || lowerName.endsWith(".markdown")
                || lowerName.endsWith(".csv") || lowerName.endsWith(".json") || lowerName.endsWith(".pdf")) {
            return true;
        }
        // 如前端未正确传递 MIME，可退化为扩展名判断；这里对常见 text/* 类型也放行
        if (fileType != null) {
            String lowerType = fileType.toLowerCase();
            if (lowerType.startsWith("text/")) {
                return true;
            }
            if ("application/pdf".equals(lowerType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 使用策略模式入口：根据文件类型选择合适的文本提取策略，生成对应任务的文章
     */
    private ArticleDTO convertFileToArticle(UploadFile uploadFile) throws IOException {
        File source = new File(uploadFile.getStoragePath());
        if (!source.exists()) {
            throw new FileNotFoundException("源文件不存在: " + uploadFile.getStoragePath());
        }

        String fileName = uploadFile.getFileName();
        String fileType = uploadFile.getFileType();

        FileToArticleConversionStrategy strategy = selectStrategy(fileName, fileType);
        String content = strategy.extractContent(source);

        // 以文件名（去掉扩展名）作为默认标题
        String title = deriveTitleFromFileName(fileName);

        ArticleDTO articleDTO = ArticleDTO.builder()
                .title(title)
                .content(content)
                .taskId(uploadFile.getTaskId())
                // 当前项目用户体系尚未打通，这里沿用文章接口中硬编码的 userId 约定
                .userId(1L)
                .build();

        return articleService.createArticle(articleDTO);
    }

    private String deriveTitleFromFileName(String fileName) {
        if (fileName == null) {
            return "未命名上传文件";
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    /**
     * 选择具体的文件转换策略
     */
    private FileToArticleConversionStrategy selectStrategy(String fileName, String fileType) {
        String lowerName = fileName == null ? "" : fileName.toLowerCase();
        String lowerType = fileType == null ? "" : fileType.toLowerCase();

        // PDF：预留 OCR 策略，目前实现为基于文本流的简易提取
        if (lowerName.endsWith(".pdf") || "application/pdf".equals(lowerType)) {
            return new PdfOcrConversionStrategy();
        }

        // 其他默认为纯文本读取
        return new PlainTextConversionStrategy();
    }

    /**
     * 文件转文章策略接口
     */
    private interface FileToArticleConversionStrategy {
        String extractContent(File file) throws IOException;
    }

    /**
     * 纯文本/Markdown 等直接按 UTF-8 读取的策略
     */
    private static class PlainTextConversionStrategy implements FileToArticleConversionStrategy {
        @Override
        public String extractContent(File file) throws IOException {
            return new String(Files.readAllBytes(file.toPath()), "UTF-8");
        }
    }

    /**
     * PDF OCR 策略占位：当前基于 PDF 文本流读取，后续可替换为真正的 OCR 能力
     */
    private static class PdfOcrConversionStrategy implements FileToArticleConversionStrategy {
        @Override
        public String extractContent(File file) throws IOException {
            // TODO: 可集成 PDFBox + OCR 引擎，这里先通过二进制占位，避免阻塞主流程
            // 为了不引入额外依赖，这里暂时返回提示信息
            // 实际项目中建议替换为 PDF 文本解析 + OCR 方案
            return "【占位实现】当前版本尚未集成 PDF OCR，请后续补充实际的文本提取逻辑。";
        }
    }

    private UploadFileDTO convertToDTO(UploadFile uploadFile) {
        return UploadFileDTO.builder()
                .id(uploadFile.getId())
                .fileIdentifier(uploadFile.getFileIdentifier())
                .fileName(uploadFile.getFileName())
                .fileType(uploadFile.getFileType())
                .fileSize(uploadFile.getFileSize())
                .fileHash(uploadFile.getFileHash())
                .totalChunks(uploadFile.getTotalChunks())
                .uploadedChunks(uploadFile.getUploadedChunks())
                .completed(uploadFile.getIsCompleted())
                .storagePath(uploadFile.getStoragePath())
                .status(uploadFile.getStatus())
                .vectorizationStatus(uploadFile.getVectorizationStatus())
                .taskId(uploadFile.getTaskId())
                .articleId(uploadFile.getArticleId())
                .build();
    }
}
