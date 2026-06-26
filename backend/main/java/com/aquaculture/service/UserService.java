package com.aquaculture.service;

import com.aquaculture.entity.User;
import com.aquaculture.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        User user = getOne(new QueryWrapper<User>()
                .eq("username", username)
                .eq("status", 1)
                .last("LIMIT 1"));

        if (user == null) {
            return null;
        }

        return password.equals(user.getPassword()) ? user : null;
    }
}
