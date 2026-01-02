package com.loopmemo.controller;

import com.loopmemo.dto.ChatRequest;
import com.loopmemo.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

/**
 * 聊天控制器 - 处理智能助手对话
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class ChatController {

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 智能助手聊天接口
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        try {
            // 这里可以调用实际的AI服务
            // 目前返回一个简单的响应，实际项目中应该调用AI模型API

            String response = generateSimpleResponse(request.getMessage());

            ChatResponse chatResponse = ChatResponse.builder()
                    .success(true)
                    .response(response)
                    .build();

            return ResponseEntity.ok(chatResponse);

        } catch (Exception e) {
            ChatResponse errorResponse = ChatResponse.builder()
                    .success(false)
                    .response("抱歉，我暂时无法回应，请稍后再试。")
                    .build();

            return ResponseEntity.ok(errorResponse);
        }
    }

    /**
     * 生成简单的响应（实际项目中应该调用AI模型）
     */
    private String generateSimpleResponse(String message) {
        // 简单的关键词匹配响应
        String lowerMessage = message.toLowerCase();

        if (lowerMessage.contains("你好") || lowerMessage.contains("hello")) {
            return "你好！我是你的智能助手，有什么可以帮助你的吗？";
        } else if (lowerMessage.contains("任务") || lowerMessage.contains("todo")) {
            return "关于任务管理，我可以帮你：\n• 添加新任务\n• 查看任务列表\n• 标记任务完成\n• 设置任务优先级\n\n你想做什么操作呢？";
        } else if (lowerMessage.contains("目标") || lowerMessage.contains("goal")) {
            return "目标管理功能包括：\n• 创建长期目标\n• 为目标分配任务\n• 跟踪目标进度\n• 设置目标截止日期\n\n需要我帮你管理目标吗？";
        } else if (lowerMessage.contains("谢谢") || lowerMessage.contains("thank")) {
            return "不用谢！很高兴能帮助到你。如果你还有其他问题，随时问我！😊";
        } else if (lowerMessage.contains("天气") || lowerMessage.contains("weather")) {
            return "关于天气查询，我建议你查看专业的天气应用。不过我可以帮你管理你的日程安排，让你在合适的时间出门！";
        } else if (lowerMessage.contains("帮助") || lowerMessage.contains("help")) {
            return "我可以帮助你：\n\n📋 任务管理：添加、编辑、完成任务\n🎯 目标管理：创建和跟踪目标\n📊 数据统计：查看完成情况\n💬 智能对话：回答你的问题\n\n有什么具体的功能你想了解吗？";
        } else {
            // 如果是比较长的问题，模拟AI思考
            if (message.length() > 20) {
                return "这是一个很有趣的问题！让我想想...\n\n基于你的描述，我建议你：\n\n1. 首先明确你的目标\n2. 制定详细的计划\n3. 分步骤执行\n4. 定期检查进度\n\n如果你需要更具体的建议，请提供更多细节！";
            } else {
                return "我理解你的意思！作为一个智能助手，我会尽力帮助你解决问题。如果你有具体的需求，比如任务管理、目标设定或者其他问题，请详细告诉我，我会给你最合适的建议。";
            }
        }
    }
}
