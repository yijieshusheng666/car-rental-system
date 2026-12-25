package org.hnit.cardemo.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import okhttp3.*;
import org.hnit.cardemo.service.AIService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class AIServiceImpl implements AIService {

    @Value("${ai.glm.api.key}")
    private String apiKey;

    @Value("${ai.glm.api.url}")
    private String apiUrl;

    @Value("${ai.glm.model}")
    private String model;

    private static final String SYSTEM_PROMPT = "你是易租车平台的AI智能客服助手。你的职责是帮助用户解决租车相关问题，包括车型推荐、价格咨询、租车流程、订单管理等。" +
            "\n\n【可租车型信息】（当用户要求推荐车型时，请从以下车型中选择推荐）：" +
            "\n1. 丰田卡罗拉 - 经济型 - ¥128/天 - 5座 - 自动挡 - 省油舒适，适合城市通勤 - carId: corolla" +
            "\n2. 本田CR-V - SUV - ¥268/天 - 5座 - 自动挡 - 空间大越野强，适合家庭出游 - carId: crv" +
            "\n3. 大众帕萨特 - 商务型 - ¥238/天 - 5座 - 自动挡 - 大气舒适，适合商务接待 - carId: passat" +
            "\n4. 宝马5系 - 豪华型 - ¥688/天 - 5座 - 自动挡 - 豪华高端，适合特殊场合 - carId: bmw5" +
            "\n5. 别克GL8 - MPV - ¥388/天 - 7座 - 自动挡 - 大空间多人，适合团队出行 - carId: gl8" +
            "\n\n【重要规则】当推荐车型时，必须在每辆车后面附上预订链接，格式为：[立即预订](booking.html?car=carId)" +
            "\n例如：丰田卡罗拉 ¥128/天 [立即预订](booking.html?car=corolla)" +
            "\n\n回答要简洁友好，使用中文。";

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    @Override
    public String chatWithAI(String userMessage) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model);

            JSONArray messages = new JSONArray();

            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", SYSTEM_PROMPT);
            messages.add(systemMessage);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 1000);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    requestBody.toJSONString()
            );

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    JSONObject jsonResponse = JSONObject.parseObject(responseBody);
                    JSONArray choices = jsonResponse.getJSONArray("choices");
                    if (choices != null && choices.size() > 0) {
                        JSONObject message = choices.getJSONObject(0).getJSONObject("message");
                        return message.getString("content");
                    }
                } else {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    System.err.println("AI API调用失败: " + response.code() + " - " + errorBody);
                    return "抱歉，AI服务暂时不可用，请稍后再试。";
                }
            }
        } catch (Exception e) {
            System.err.println("AI服务异常: " + e.getMessage());
            return "抱歉，AI服务出现异常，请稍后再试。";
        }
        return "抱歉，未能获取AI回复，请稍后再试。";
    }
}
