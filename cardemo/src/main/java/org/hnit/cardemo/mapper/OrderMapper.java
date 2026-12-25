package org.hnit.cardemo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.hnit.cardemo.entity.Order;

@Mapper
public interface OrderMapper {

    @Insert("INSERT INTO rental_order(user_id, car_id, start_time, end_time, total_amount, status, contact_phone, remark, create_time) " +
            "VALUES(#{userId}, #{carId}, #{startTime}, #{endTime}, #{totalAmount}, #{status}, #{contactPhone}, #{remark}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Select("SELECT o.*, c.brand as carBrand, c.model as carModel, CONCAT(c.brand, c.model) as carName " +
            "FROM rental_order o LEFT JOIN car c ON o.car_id = c.id " +
            "ORDER BY o.create_time DESC")
    List<Order> selectAll();

    @Select("SELECT o.*, c.brand as carBrand, c.model as carModel, CONCAT(c.brand, c.model) as carName " +
            "FROM rental_order o LEFT JOIN car c ON o.car_id = c.id " +
            "WHERE o.user_id=#{userId} ORDER BY o.create_time DESC")
    List<Order> selectByUserId(Long userId);

    @Select("SELECT o.*, c.brand as carBrand, c.model as carModel, CONCAT(c.brand, c.model) as carName " +
            "FROM rental_order o LEFT JOIN car c ON o.car_id = c.id " +
            "WHERE o.id=#{id}")
    Order selectById(Long id);

    @Update("UPDATE rental_order SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM rental_order WHERE id=#{id}")
    int deleteById(Long id);
}
