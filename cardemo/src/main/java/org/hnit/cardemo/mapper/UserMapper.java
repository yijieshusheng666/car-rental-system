package org.hnit.cardemo.mapper;

import org.apache.ibatis.annotations.*;
import org.hnit.cardemo.entity.*;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM rental_users WHERE id=#{id}")
    User selectById(long id);

    @Select("SELECT * FROM rental_users WHERE username=#{account} OR phone=#{account}")
    User selectByAccount(String account);

    @Select("SELECT id,username,phone,status,admin FROM rental_users ORDER BY id")
    List<User> selectAll();

    @Select("SELECT COUNT(*) FROM rental_users WHERE admin=FALSE")
    long countCustomers();

    @Insert("INSERT INTO rental_users(username,phone,password,admin) VALUES(#{username},#{phone},#{password},#{admin})")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(User user);

    @Update("UPDATE rental_users SET password=#{hash},auth_version=auth_version+1 WHERE id=#{id} AND auth_version=#{version}")
    int updatePassword(long id, String hash, int version);

    @Update("UPDATE rental_users SET status=#{status},auth_version=auth_version+1 WHERE id=#{id} AND admin=FALSE")
    int updateStatus(long id, int status);
}
