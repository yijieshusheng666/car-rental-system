package org.hnit.cardemo.controller;

import org.hnit.cardemo.common.Result;
import org.hnit.cardemo.service.AIService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import static org.hnit.cardemo.common.ApiException.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {
    private final AIService ai;

    public AIController(AIService ai) {
        this.ai = ai;
    }

    @PostMapping("/chat")
    public Result<AIService.Answer> chat(@RequestBody Map<String,String> body) {
        String question = body.get("message");
        require(validText(question,500), "请输入 500 字以内的租车问题");
        return Result.success(ai.answer(question.trim()));
    }
}
