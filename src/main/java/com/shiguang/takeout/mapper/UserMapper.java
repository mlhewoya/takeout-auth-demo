package com.shiguang.takeout.mapper;

import com.shiguang.takeout.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    User getByUsername(String username);
    void insert(User user);
    User getById(Long id);
}