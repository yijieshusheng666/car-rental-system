package org.hnit.cardemo.mapper;

import org.apache.ibatis.annotations.*;
import org.hnit.cardemo.entity.*;
import java.util.List;
import java.time.LocalDateTime;

@Mapper
public interface CarMapper {
    String CATALOG = """
        SELECT c.*,COALESCE(r.review_count,0) review_count,r.rating FROM rental_cars c
        LEFT JOIN (
          SELECT o.car_id,COUNT(*) review_count,ROUND(AVG(v.rating),1) rating
          FROM rental_reviews v JOIN rental_orders o ON o.id=v.order_id GROUP BY o.car_id
        ) r ON r.car_id=c.id
        """;

    @Select(CATALOG + " ORDER BY c.id")
    List<Car> selectAll();

    @Select(CATALOG + """
        WHERE c.status=0 AND NOT EXISTS (SELECT 1 FROM rental_orders o
          WHERE o.car_id=c.id AND o.status IN (1,2) AND o.start_time < #{end} AND o.end_time > #{start})
        ORDER BY c.id
        """)
    List<Car> available(LocalDateTime start, LocalDateTime end);

    @Select(CATALOG + " WHERE c.id=#{id}")
    Car selectById(long id);

    @Select(CATALOG + " WHERE c.car_key=#{key}")
    Car selectByKey(String key);

    @Select("SELECT * FROM rental_cars WHERE id=#{id} FOR UPDATE")
    Car lock(long id);

    @Select("SELECT * FROM rental_stores ORDER BY id")
    List<Store> stores();

    @Select("SELECT * FROM rental_stores WHERE id=#{id}")
    Store store(long id);

    @Insert("""
        INSERT INTO rental_cars(car_key,brand,model,plate_number,color,daily_price,status,image_url,
          description,category,engine,transmission,seats)
        VALUES(#{carKey},#{brand},#{model},#{plateNumber},#{color},#{dailyPrice},#{status},#{imageUrl},
          #{description},#{category},#{engine},#{transmission},#{seats})
        """)
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(Car car);

    @Update("""
        UPDATE rental_cars SET brand=#{brand},model=#{model},plate_number=#{plateNumber},
          color=#{color},daily_price=#{dailyPrice},status=#{status},image_url=#{imageUrl},
          description=#{description},category=#{category},engine=#{engine},
          transmission=#{transmission},seats=#{seats} WHERE id=#{id}
        """)
    int update(Car car);

    @Update("UPDATE rental_cars SET status=#{status} WHERE id=#{id}")
    int setStatus(long id, int status);

    @Delete("DELETE FROM rental_cars WHERE id=#{id}")
    int deleteById(long id);
}
