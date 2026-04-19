package org.example.lab.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.lab.entity.User;

import java.util.List;

public interface UserMapper {
    int insert(User user);

    int update(User user);

    int deleteById(Integer userId);

    User selectById(Integer userId);

    User selectByUsername(String username);

    User selectByStudentNo(String studentNo);

    List<User> selectAll();

    List<User> selectByPage(@Param("start") Integer start, @Param("pageSize") Integer pageSize);

    Integer selectCount();

    int updateLastLoginTime(@Param("userId") Integer userId);
}
