package org.hnit.cardemo;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.hnit.cardemo.common.RentalData;
import org.hnit.cardemo.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:tests;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "ai.glm.api.key=",
    "rental.admin-password=TestAdministrator1"
})
@AutoConfigureMockMvc
class CardemoApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    private static final String ADMIN = "/api/admin/";
    private static final String CREATE = "/api/order/create";
    private static final String PASSWORD = "Testing1234";

    private ResultActions call(MockHttpServletRequestBuilder req, MockHttpSession session, Object payload) throws Exception {
        req.header("X-Requested-With","Yizuche").contentType(MediaType.APPLICATION_JSON);
        if (session != null) req.session(session);
        if (payload != null) req.content(json.writeValueAsBytes(payload));
        return mvc.perform(req);
    }

    private JsonNode data(ResultActions actions) throws Exception {
        return json.readTree(actions.andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()).get("data");
    }

    private MockHttpSession account(String username, String phone) throws Exception {
        return (MockHttpSession) call(post("/api/user/register"),null,
                Map.of("account",username,"phone",phone,"password",PASSWORD,"admin",true))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.admin").value(false))
                .andExpect(jsonPath("$.data.password").doesNotExist()).andReturn().getRequest().getSession(false);
    }

    private MockHttpSession admin() throws Exception {
        return (MockHttpSession) call(post("/api/user/login"),null,
                Map.of("account","admin","password","TestAdministrator1"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    private ObjectNode order(long car, int offset, int days) {
        LocalDateTime start = LocalDate.now(RentalData.ZONE).plusDays(offset).atTime(10,0);
        return json.createObjectNode().put("carId",car).put("storeId",1).put("plan",1)
                .put("startTime",start.toString()).put("endTime",start.plusDays(days).toString())
                .put("contactName","测试").put("contactPhone","13800000000").put("payment","微信支付")
                .put("userId",1).put("status",3);
    }

    @Test
    void catalogIsBackedByStoresAndCars() throws Exception {
        assertThat(data(mvc.perform(get("/api/store"))).size()).isEqualTo(12);
        assertThat(data(mvc.perform(get("/api/car/corolla"))).get("dailyPrice").asDouble()).isEqualTo(128);
        mvc.perform(get("/api/car/missing")).andExpect(status().isNotFound());
        mvc.perform(get("/api/admin/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/order")).andExpect(status().isUnauthorized());
        mvc.perform(post(CREATE)).andExpect(status().isForbidden());
    }

    @Test
    void identityIsServerSideAndPasswordRotationInvalidatesSessions() throws Exception {
        var user = account("测试用户","13800000011");
        call(get(ADMIN+"stats"),user,null).andExpect(status().isForbidden());
        call(post("/api/user/code"),null,Map.of("phone",RentalData.DEMO_PHONE)).andExpect(status().isBadRequest());
        call(post("/api/user/register"),null,Map.of("account","其他用户","phone","13800000011","password",PASSWORD))
                .andExpect(status().isConflict());
        String hash = jdbc.queryForObject("SELECT password FROM rental_users WHERE phone='13800000011'",String.class);
        assertThat(hash).isNotEqualTo(PASSWORD).startsWith("$2");
        var other = (MockHttpSession) call(post("/api/user/login"),null,Map.of("phone","13800000011","password",PASSWORD))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        call(put("/api/user/password"),user,Map.of("currentPassword","wrong","newPassword","changed123"))
                .andExpect(status().isBadRequest());
        call(put("/api/user/password"),user,Map.of("currentPassword",PASSWORD,"newPassword","changed123"))
                .andExpect(status().isOk());
        call(get("/api/user/info"),other,null).andExpect(status().isUnauthorized());
    }

    @Test
    void maintenanceAndAvailabilityMatchTheSearchWindow() throws Exception {
        var user = account("行程测试","13800000017");
        var manager = admin();
        var car = (ObjectNode) data(call(get(ADMIN+"cars"),manager,null)).get(6);
        car.put("status",2);
        call(put(ADMIN+"car/7"),manager,car).andExpect(status().isOk());
        call(post(CREATE),user,order(7,4,2)).andExpect(status().isBadRequest());
        car.put("status",0);
        call(put(ADMIN+"car/7"),manager,car).andExpect(status().isOk());
        var booking = order(7,4,2);
        call(post(CREATE),user,booking).andExpect(status().isOk());
        String path = "/api/car?start="+booking.get("startTime").asText()+"&end="+booking.get("endTime").asText();
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.data[?(@.id==7)]").isEmpty());
        car.put("model","替换车型");
        call(put(ADMIN+"car/7"),manager,car).andExpect(status().isBadRequest());
        mvc.perform(get("/api/car/7")).andExpect(jsonPath("$.data.plateNumber").doesNotExist());
    }

    @Test
    void localAssistantUsesInventoryAndDoesNotRequireCredentials() throws Exception {
        var answer = data(call(post("/api/ai/chat"),null,Map.of("message","预算 150 元的经济型车")));
        assertThat(answer.get("car").get("dailyPrice").asDouble()).isLessThanOrEqualTo(150);
        assertThat(answer.get("car").get("category").asText()).isEqualTo("经济型");
        assertThat(answer.get("car").get("plateNumber").isNull()).isTrue();
        call(post("/api/ai/chat"),null,Map.of("message"," ")).andExpect(status().isBadRequest());
    }

    @Test
    void authoritativePriceAndRentalBoundaries() throws Exception {
        var user = account("订单测试","13800000012");
        call(post(CREATE),user,order(1,-1,1)).andExpect(status().isBadRequest());
        call(post(CREATE),user,order(1,2,0)).andExpect(status().isBadRequest());
        call(post(CREATE),user,order(1,2,91)).andExpect(status().isBadRequest());
        call(post(CREATE),user,order(1,2,1).put("plan",8)).andExpect(status().isBadRequest());
        call(post(CREATE),user,order(1,2,1).put("totalAmount",1)).andExpect(status().isConflict());
        call(post(CREATE),user,order(1,2,1).put("storeId",500)).andExpect(status().isBadRequest());
        var first = data(call(post(CREATE),user,order(1,2,7)));
        assertThat(first.get("totalAmount").asDouble()).isEqualTo(1036.40);
        assertThat(first.get("userId").asLong()).isNotEqualTo(1);
        assertThat(first.get("status").asInt()).isEqualTo(1);
        call(post(CREATE),user,order(1,3,2)).andExpect(status().isConflict());
        var adjacent = order(1,9,1);
        adjacent.put("endTime",LocalDateTime.parse(adjacent.get("endTime").asText()).plusMinutes(1).toString());
        assertThat(data(call(post(CREATE),user,adjacent)).get("totalAmount").asDouble()).isEqualTo(336);
        assertThat(OrderService.price(new BigDecimal("100.05"),7,2)).isEqualByComparingTo("1000.31");
    }

    @Test
    void cancellationPreservesOrderAndReopensInventory() throws Exception {
        var user = account("取消测试","13800000013");
        var other = account("其他租客","13800000014");
        var request = order(2,2,1);
        var id = data(call(post(CREATE),user,request)).get("id").asLong();
        var path = "/api/order/cancel/"+id;
        call(put(path),other,null).andExpect(status().isForbidden());
        call(get("/api/order/"+id),other,null).andExpect(status().isNotFound());
        call(post("/api/review"),user,Map.of("orderId",id,"rating",5,"content","尚未完成"))
                .andExpect(status().isBadRequest());
        call(put(path),user,null).andExpect(status().isOk());
        call(put(path),user,null).andExpect(status().isBadRequest());
        assertThat(data(call(get("/api/order/"+id),user,null)).get("status").asInt()).isEqualTo(4);
        call(post(CREATE),other,request).andExpect(status().isOk());
    }

    @Test
    void onlyOneConcurrentReservationCanWin() throws Exception {
        var user = account("并发测试","13800000015");
        var request = order(3,5,2);
        var pool = Executors.newFixedThreadPool(3);
        var gate = new CyclicBarrier(3);
        try {
            Callable<Integer> attempt = () -> {
                gate.await(5,TimeUnit.SECONDS);
                return call(post(CREATE),user,request).andReturn().getResponse().getStatus();
            };
            List<Integer> results = new ArrayList<>();
            for (var future : pool.invokeAll(List.of(attempt,attempt,attempt))) results.add(future.get());
            assertThat(results).containsExactlyInAnyOrder(200,409,409);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void pickupReturnRevenueAndOneReviewPerCompletedRental() throws Exception {
        var user = account("还车测试","13800000016");
        var manager = admin();
        var order = data(call(post(CREATE),user,order(4,1,1)));
        long id = order.get("id").asLong();
        String path = ADMIN+"order/"+id+"/status?status=";
        call(put(path+3),manager,null).andExpect(status().isBadRequest());
        call(put(path+2),manager,null).andExpect(status().isBadRequest());
        jdbc.update("UPDATE rental_orders SET start_time=?,end_time=? WHERE id=?",
                LocalDateTime.now(RentalData.ZONE).minusHours(1), LocalDateTime.now(RentalData.ZONE).plusHours(23),id);
        call(put(path+2),manager,null).andExpect(status().isOk());
        assertThat(data(call(get("/api/car/4"),null,null)).get("status").asInt()).isEqualTo(1);
        call(put(path+4),manager,null).andExpect(status().isBadRequest());
        call(put(path+3),manager,null).andExpect(status().isOk());
        assertThat(data(call(get("/api/car/4"),null,null)).get("status").asInt()).isZero();
        assertThat(data(call(get(ADMIN+"stats"),manager,null)).get("totalRevenue").asDouble())
                .isEqualTo(order.get("totalAmount").asDouble());
        var review = Map.of("orderId",id,"rating",5,"content","还车方便");
        call(post("/api/review"),manager,review).andExpect(status().isBadRequest());
        call(post("/api/review"),user,review).andExpect(status().isOk());
        call(post("/api/review"),user,review).andExpect(status().isConflict());
        assertThat(data(mvc.perform(get("/api/review?carId=4"))).size()).isEqualTo(1);
        assertThat(data(mvc.perform(get("/api/review?carId=1"))).size()).isZero();
        call(delete(ADMIN+"car/4"),manager,null).andExpect(status().isConflict());
    }
}
