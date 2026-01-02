package com.loopmemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.loopmemo.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT * FROM users WHERE username = #{username} LIMIT 1")
    User selectByUsername(String username);
    
    @Select("SELECT * FROM users WHERE email = #{email} LIMIT 1")
    User selectByEmail(String email);
    
    @Select("SELECT COUNT(*) > 0 FROM users WHERE username = #{username}")
    Boolean existsByUsername(String username);
    
    @Select("SELECT COUNT(*) > 0 FROM users WHERE email = #{email}")
    Boolean existsByEmail(String email);
}

