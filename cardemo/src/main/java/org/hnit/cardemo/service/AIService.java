package org.hnit.cardemo.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.hnit.cardemo.entity.Car;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class AIService {
    public record Answer(String text, Car car, String mode) {}

    private final CarService cars;
    private final RestClient client;
    @Value("${ai.glm.api.key}") private String key;
    @Value("${ai.glm.api.url}") private String url;
    @Value("${ai.glm.model}") private String model;

    public AIService(CarService cars) {
        this.cars = cars;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(10000);
        client = RestClient.builder().requestFactory(factory).build();
    }

    public Answer answer(String question) {
        if (question.matches(".*(退订|取消|修改|订单).*"))
            return local("在「我的订单」查看详情。待取车时可免费退订，若要修改行程，请退订后重新预订。已取车请联系门店。");
        if (question.matches(".*(保险|保障).*"))
            return local("基本保险已含在租金内。全面保障每天加 30 元，增加车损和第三方责任保障。尊享保障每天加 50 元，另含意外保障及道路救援。仅作模拟演示。");
        if (question.matches(".*(多日|套餐|优惠|计费).*"))
            return local("每 24 小时计一天，不足一天按一天计算。租满 7 天，整段车辆租金打 9 折。保险另计，每单服务费 20 元。");
        List<Car> fleet = cars.available(null,null);
        String text = question.toUpperCase(Locale.ROOT);
        String type = text.matches(".*(家庭|多人|七座|7座|MPV).*") ? "MPV" :
                text.matches(".*(SUV|越野|自驾游).*") ? "SUV" :
                text.contains("商务") ? "商务型" : text.contains("豪华") ? "豪华型" :
                text.matches(".*(经济|省油|便宜|性价比).*") ? "经济型" : "";
        var budget = Pattern.compile("([0-9]{2,5})").matcher(text);
        int limit = budget.find() ? Integer.parseInt(budget.group(1)) : Integer.MAX_VALUE;
        if (!type.isEmpty() || limit < Integer.MAX_VALUE || text.matches(".*(租车|推荐|车型|选车).*")) {
            Car car = fleet.stream().filter(c -> c.category.contains(type) && c.dailyPrice.doubleValue()<=limit)
                    .min(Comparator.comparing(c -> c.dailyPrice)).orElse(null);
            if (car == null) return local("暂时没有符合预算的可租车辆。试试调整日租预算或车型。");
            car.plateNumber = null;
            return new Answer("按当前可租车辆的日租金为您推荐"+car.brand+car.model+"，共"+car.seats+"座。可在详情页确认租期和费用。",
                    car, "本地车型推荐");
        }
        if (!key.isBlank()) {
            try {
                String prompt = "你是易租车客服。只回答一般租车流程，不编造报价、库存或订单，不索取个人信息。请用简洁中文纯文本回答。";
                JsonNode result = client.post().uri(url).headers(h -> h.setBearerAuth(key))
                        .body(Map.of("model",model,"messages",List.of(
                                Map.of("role","system","content",prompt),Map.of("role","user","content",question))))
                        .retrieve().body(JsonNode.class);
                if (result != null) {
                    String answer = result.path("choices").path(0).path("message").path("content").asText();
                    if (!answer.isBlank()) return new Answer(answer,null,"GLM");
                }
            } catch (RestClientException ignored) {
                // A missing provider must not break the local booking guide.
            }
        }
        return local("首页选择门店和租期，再选车、确认保险并提交模拟支付。取车时携带驾驶证和身份证件。您也可以告诉我车型或每日预算。");
    }

    private Answer local(String message) {
        return new Answer(message,null,"本地租车指南");
    }
}
