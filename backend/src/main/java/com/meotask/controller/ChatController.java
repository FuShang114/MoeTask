package com.meotask.controller;

import com.meotask.dto.ChatRequest;
import com.meotask.dto.ChatResponse;
import com.meotask.grpc.AgentGrpcClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 聊天控制器 - 处理智能助手对话
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class ChatController {

    private final AgentGrpcClient agentGrpcClient;

    /**
     * 智能助手聊天接口
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        try {
            // 通过 gRPC 调用 Python Agent 的 Chat 接口
            String response = agentGrpcClient.chat(request.getMessage(), null);

            ChatResponse chatResponse = ChatResponse.builder()
                    .success(true)
                    .response(response)
                    .build();

            return ResponseEntity.ok(chatResponse);

        } catch (Exception e) {
            ChatResponse errorResponse = ChatResponse.builder()
                    .success(false)
                    .response("抱歉，Agent 服务暂时不可用，请稍后再试。")
                    .build();

            return ResponseEntity.ok(errorResponse);
        }
    }
}
