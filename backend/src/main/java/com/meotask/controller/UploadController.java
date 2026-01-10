package com.meotask.controller;

import com.meotask.dto.UploadFileDTO;
import com.meotask.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {
    private final UploadService uploadService;

    @PostMapping("/init")
    public ResponseEntity<UploadFileDTO> initUpload(
            @RequestParam("fileName") String fileName,
            @RequestParam("fileSize") Long fileSize,
            @RequestParam("fileType") String fileType,
            @RequestParam("chunkSize") Integer chunkSize,
            @RequestParam("fileHash") String fileHash,
            @RequestParam(value = "taskId", required = false) Long taskId
    ) {
        UploadFileDTO uploadInfo = uploadService.initUpload(fileName, fileSize, fileType, fileHash, chunkSize, taskId);
        return new ResponseEntity<>(uploadInfo, HttpStatus.OK);
    }

    @GetMapping("/check-duplicate")
    public ResponseEntity<UploadFileDTO> checkDuplicate(
            @RequestParam("fileName") String fileName,
            @RequestParam("fileSize") Long fileSize,
            @RequestParam("fileHash") String fileHash
    ) {
        UploadFileDTO duplicateFile = uploadService.checkDuplicate(fileName, fileSize, fileHash);
        if (duplicateFile != null) {
            return new ResponseEntity<>(duplicateFile, HttpStatus.OK);
        }
        return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    }

    @PostMapping("/chunk")
    public ResponseEntity<Map<String, Object>> uploadChunk(
            @RequestParam("fileIdentifier") String fileIdentifier,
            @RequestParam("chunkIndex") Integer chunkIndex,
            @RequestParam("file") MultipartFile chunkData
    ) {
        boolean success = uploadService.uploadChunk(fileIdentifier, chunkIndex, chunkData);
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/complete")
    public ResponseEntity<UploadFileDTO> completeUpload(
            @RequestParam("fileIdentifier") String fileIdentifier
    ) {
        UploadFileDTO uploadInfo = uploadService.completeUpload(fileIdentifier);
        return new ResponseEntity<>(uploadInfo, HttpStatus.OK);
    }

    @GetMapping("/chunks/{fileIdentifier}")
    public ResponseEntity<Map<String, Object>> getUploadedChunks(
            @PathVariable("fileIdentifier") String fileIdentifier
    ) {
        Set<Integer> uploadedChunks = uploadService.getUploadedChunks(fileIdentifier);
        Map<String, Object> response = new HashMap<>();
        response.put("uploadedChunks", uploadedChunks);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/status/{fileIdentifier}")
    public ResponseEntity<UploadFileDTO> checkUploadStatus(
            @PathVariable("fileIdentifier") String fileIdentifier
    ) {
        UploadFileDTO status = uploadService.checkUploadStatus(fileIdentifier);
        if (status == null) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(status, HttpStatus.OK);
    }
}