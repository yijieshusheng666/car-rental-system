package org.hnit.cardemo.mapper;

import org.apache.ibatis.annotations.*;
import org.hnit.cardemo.entity.*;
import java.util.List;
import java.time.LocalDateTime;

@Mapper
public interface OrderMapper {
    String DETAILS = """
        SELECT o.*, CONCAT(c.brand,' ',c.model) car_name, c.image_url, s.name store_name,
            CASE WHEN r.id IS NULL THEN FALSE ELSE TRUE END reviewed
        FROM rental_orders o JOIN rental_cars c ON o.car_id=c.id
          JOIN rental_stores s ON s.id=o.store_id
          LEFT JOIN rental_reviews r ON r.order_id=o.id
        """;
    String RECENT = " ORDER BY o.create_time DESC,o.id DESC";

    @Insert("""
        INSERT INTO rental_orders(user_id,car_id,store_id,start_time,end_time,daily_price,plan,total_amount,
          status,contact_name,contact_phone,payment,remark,create_time)
        VALUES(#{userId},#{carId},#{storeId},#{startTime},#{endTime},#{dailyPrice},#{plan},#{totalAmount},
          #{status},#{contactName},#{contactPhone},#{payment},#{remark},#{createTime})
        """)
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(Order order);

    @Select(DETAILS + RECENT)
    List<Order> selectAll();

    @Select(DETAILS + " WHERE o.user_id=#{userId}" + RECENT)
    List<Order> selectByUserId(long userId);

    @Select(DETAILS + " WHERE o.id=#{id}")
    Order selectById(long id);

    @Select("SELECT * FROM rental_orders WHERE id=#{id} FOR UPDATE")
    Order lock(long id);

    @Select("""
        SELECT COUNT(*) FROM rental_orders WHERE car_id=#{carId} AND status IN (1,2)
            AND start_time < #{end} AND end_time > #{start}
        """)
    long conflicts(long carId, LocalDateTime start, LocalDateTime end);

    @Select("SELECT COUNT(*) FROM rental_orders WHERE car_id=#{id} AND status IN (1,2)")
    long active(long id);

    @Select("SELECT COUNT(*) FROM rental_orders WHERE car_id=#{id}")
    long history(long id);

    @Update("UPDATE rental_orders SET status=#{status} WHERE id=#{id}")
    int updateStatus(long id, int status);
}
