package org.hnit.cardemo.common;

import org.hnit.cardemo.entity.User;
import org.hnit.cardemo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.nio.charset.StandardCharsets;

@Component
public class RentalData implements ApplicationRunner {
    public static final String DEMO_PHONE = "13800000000";
    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private final JdbcTemplate jdbc;
    private final UserMapper users;
    private final Environment env;

    @Value("${rental.admin-password}")
    private String adminPassword;

    public RentalData(JdbcTemplate jdbc, UserMapper users, Environment env) {
        this.jdbc = jdbc;
        this.users = users;
        this.env = env;
    }

    public boolean demo() {
        return env.matchesProfiles("demo");
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (demo() && (!env.getRequiredProperty("spring.datasource.url").startsWith("jdbc:h2:mem:")
                || !"127.0.0.1".equals(env.getProperty("server.address")) || env.matchesProfiles("mysql"))) {
            throw new IllegalStateException("演示模式仅允许本地内存库");
        }
        if (jdbc.queryForObject("SELECT COUNT(*) FROM rental_stores", Long.class) == 0) {
            ResourceDatabasePopulator seed = new ResourceDatabasePopulator(new ClassPathResource("sql/catalog.sql"));
            seed.setSqlScriptEncoding("UTF-8");
            seed.execute(jdbc.getDataSource());
        }
        if (demo()) {
            create("admin", null, "AdminDemo2026!", true);
            create("小陈", DEMO_PHONE, "RentalDemo2026!", false);
            examples();
        } else if (!adminPassword.isBlank() && users.selectByAccount("admin") == null) {
            if (adminPassword.length() < 12 || adminPassword.length() > 64 ||
                    adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException("初始管理密码须为 12–64 位，最多 72 字节");
            }
            create("admin", null, adminPassword, true);
        }
    }

    private void create(String name, String phone, String password, boolean admin) {
        User user = new User();
        user.username = name;
        user.password = Access.PASSWORDS.encode(password);
        user.phone = phone;
        user.admin = admin;
        users.insert(user);
    }

    private void examples() {
        LocalDateTime today = LocalDate.now(ZONE).atTime(10,0);
        User customer = users.selectByAccount(DEMO_PHONE);
        // Keep the guest's three orders separate from historical reviews and admin statistics.
        create("李明", "13800000001", java.util.UUID.randomUUID().toString(), false);
        create("周琳", "13800000002", java.util.UUID.randomUUID().toString(), false);
        User li = users.selectByAccount("李明");
        User zhou = users.selectByAccount("周琳");
        int[] fleet = {1,13,3,4,5,6,7,8,2,3,1,12,1,2,5};
        String[] notes = {"取还车都很方便，费用和预订时一致。","车内整洁，取车手续很快。",
                "座椅坐着舒服，门店工作人员很耐心。","车况不错，周末出行很方便。"};
        for (int i = 0; i < fleet.length; i++) {
            int status = i == 0 || i == 11 ? 1 : i == 1 ? 2 : i == 14 ? 4 : 3;
            User user = i < 3 ? customer : i % 2 == 0 ? li : zhou;
            LocalDateTime start = i == 0 ? today.plusDays(5) : i == 1 ? today.minusDays(1) : today.minusDays(3L*i);
            if (i == 11) start = LocalDateTime.now(ZONE).minusHours(1).withSecond(0).withNano(0);
            jdbc.update("""
                INSERT INTO rental_orders(user_id,car_id,store_id,start_time,end_time,daily_price,plan,total_amount,
                    status,contact_name,contact_phone,payment,create_time)
                SELECT ?,id,1,?,?,daily_price,0,daily_price*2+20,?,?,?,'微信支付',?
                FROM rental_cars WHERE id=?
                """,user.id,start,start.plusDays(2),status,user.username,user.phone,today.minusDays(3L*i+1),fleet[i]);
            if (status == 2) jdbc.update("UPDATE rental_cars SET status=1 WHERE id=?",fleet[i]);
            if (status == 3 && i != 2) jdbc.update("""
                INSERT INTO rental_reviews(order_id,rating,content,create_time) VALUES(?,?,?,?)
                """,i+1,i%4==0?4:5,notes[i%notes.length],start.plusDays(2));
        }
    }
}
