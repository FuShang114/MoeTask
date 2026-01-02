package com.loopmemo.service.impl;

import com.loopmemo.dto.UploadFileDTO;
import com.loopmemo.mapper.UploadFileMapper;
import com.loopmemo.model.UploadFile;
import com.loopmemo.service.RabbitMQService;
import com.loopmemo.service.UploadService;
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

/**
 * 文件上传服务实现类
 */
@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {
    
    private final UploadFileMapper uploadFileMapper;
    private final RabbitMQService rabbitMQService;
    
    private static final String UPLOAD_DIR = "D:/loopmemoFile/";
    private static final String CHUNKS_SUBDIR = "chunks/";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy/MM/dd/");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadFileDTO initUpload(String fileName, Long fileSize, String fileType, String fileHash, Integer chunkSize) {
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
            String datePath = DATE_FORMAT.format(uploadFile.getCreateTime());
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
            String datePath = DATE_FORMAT.format(uploadFile.getCreateTime());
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
            uploadFile.setVectorizationStatus("pending");
            uploadFileMapper.updateById(uploadFile);

            // 发送 RabbitMQ 消息，通知需要向量化处理
            rabbitMQService.sendKnowledgeFileMessage(uploadFile.getStoragePath());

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
        String datePath = DATE_FORMAT.format(uploadFile.getCreateTime());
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
                .vectorizationStatus(uploadFile.getVectorizationStatus())
                .build();
    }
}
