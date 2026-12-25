package org.hnit.cardemo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.hnit.cardemo.entity.Car;

@Mapper
public interface CarMapper {

    @Select("SELECT * FROM car ORDER BY id")
    List<Car> selectAll();

    @Select("SELECT * FROM car WHERE id=#{id}")
    Car selectById(Long id);

    @Insert("INSERT INTO car(brand, model, plate_number, color, daily_price, status, image_url, description, create_time) " +
            "VALUES(#{brand}, #{model}, #{plateNumber}, #{color}, #{dailyPrice}, #{status}, #{imageUrl}, #{description}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Car car);

    @Update("UPDATE car SET brand=#{brand}, model=#{model}, plate_number=#{plateNumber}, color=#{color}, " +
            "daily_price=#{dailyPrice}, status=#{status}, image_url=#{imageUrl}, description=#{description} WHERE id=#{id}")
    int update(Car car);

    @Delete("DELETE FROM car WHERE id=#{id}")
    int deleteById(Long id);
}
