package org.hnit.cardemo.mapper;

import org.apache.ibatis.annotations.*;
import org.hnit.cardemo.entity.*;
import java.util.List;

@Mapper
public interface ReviewMapper {
    String VIEW = """
        SELECT r.*, o.user_id, CONCAT(c.brand,' ',c.model) car_name, CONCAT(LEFT(u.username,1),'**') user_name
        FROM rental_reviews r JOIN rental_orders o ON o.id=r.order_id
          JOIN rental_cars c ON c.id=o.car_id JOIN rental_users u ON u.id=o.user_id
        """;

    @Insert("INSERT INTO rental_reviews(order_id,rating,content,create_time) VALUES(#{orderId},#{rating},#{content},#{createTime})")
    int insert(Review review);

    @Select(VIEW + " WHERE (#{carId} IS NULL OR o.car_id=#{carId}) ORDER BY r.create_time DESC")
    List<Review> selectAll(Long carId);

    @Select(VIEW + " WHERE o.user_id=#{userId} ORDER BY r.create_time DESC")
    List<Review> selectByUserId(long userId);

    @Select(VIEW + " WHERE o.id=#{orderId}")
    Review selectByOrderId(long orderId);

    @Delete("DELETE FROM rental_reviews WHERE id=#{id}")
    int deleteById(long id);
}
