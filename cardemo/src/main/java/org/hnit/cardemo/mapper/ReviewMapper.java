package org.hnit.cardemo.mapper;

import org.apache.ibatis.annotations.*;
import org.hnit.cardemo.entity.Review;
import java.util.List;

@Mapper
public interface ReviewMapper {

    @Insert("INSERT INTO review(user_id, order_id, car_name, rating, content, user_name, create_time) " +
            "VALUES(#{userId}, #{orderId}, #{carName}, #{rating}, #{content}, #{userName}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Review review);

    @Select("SELECT * FROM review ORDER BY create_time DESC")
    List<Review> selectAll();

    @Select("SELECT * FROM review WHERE user_id=#{userId} ORDER BY create_time DESC")
    List<Review> selectByUserId(Long userId);

    @Select("SELECT * FROM review WHERE order_id=#{orderId}")
    Review selectByOrderId(Long orderId);

    @Delete("DELETE FROM review WHERE id=#{id}")
    int deleteById(Long id);
}
