package com.meotask.controller;

import com.meotask.dto.RagRequest;
import com.meotask.dto.RagResponse;
import com.meotask.grpc.AgentGrpcClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * RAG控制器 - 处理检索增强生成
 */
@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class RagController {

    private final AgentGrpcClient agentGrpcClient;

    /**
     * RAG检索接口 - 仅返回检索结果
     */
    @PostMapping("/retrieve")
    public ResponseEntity<RagResponse> retrieve(@RequestBody RagRequest request) {
        try {
            // 通过 gRPC 调用 Python Agent 的 RAG 检索接口
            String response = agentGrpcClient.ragRetrieve(
                request.getQuery(),
                request.getUserId(),
                request.getTopK()
            );

            RagResponse ragResponse = RagResponse.builder()
                    .success(true)
                    .data(response)
                    .build();

            return ResponseEntity.ok(ragResponse);

        } catch (Exception e) {
            RagResponse errorResponse = RagResponse.builder()
                    .success(false)
                    .error("RAG检索服务暂时不可用，请稍后再试。")
                    .build();

            return ResponseEntity.ok(errorResponse);
        }
    }

    /**
     * RAG生成接口 - 检索并生成答案
     */
    @PostMapping("/generate")
    public ResponseEntity<RagResponse> generate(@RequestBody RagRequest request) {
        try {
            // 通过 gRPC 调用 Python Agent 的 RAG 生成接口
            String response = agentGrpcClient.ragGenerate(
                request.getQuery(),
                request.getUserId(),
                request.getTopK()
            );

            RagResponse ragResponse = RagResponse.builder()
                    .success(true)
                    .data(response)
                    .build();

            return ResponseEntity.ok(ragResponse);

        } catch (Exception e) {
            RagResponse errorResponse = RagResponse.builder()
                    .success(false)
                    .error("RAG生成服务暂时不可用，请稍后再试。")
                    .build();

            return ResponseEntity.ok(errorResponse);
        }
    }
}

