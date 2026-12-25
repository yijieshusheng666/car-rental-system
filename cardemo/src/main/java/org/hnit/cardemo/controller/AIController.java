package org.hnit.cardemo.controller;

import org.hnit.cardemo.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String userMessage = request.get("message");
            if (userMessage == null || userMessage.trim().isEmpty()) {
                result.put("code", 400);
                result.put("message", "消息不能为空");
                return result;
            }

            String aiResponse = aiService.chatWithAI(userMessage.trim());
            result.put("code", 200);
            result.put("message", "成功");
            result.put("data", aiResponse);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "AI服务异常: " + e.getMessage());
        }
        return result;
    }
}
