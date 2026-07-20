package com.aquaculture.service;

import com.aquaculture.entity.User;
import com.aquaculture.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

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

        if (passwordEncoder.matches(password, user.getPassword())) {
            user.setPassword(null);
            return user;
        }

        return null;
    }

    public boolean addUser(User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return false;
        }
        User exist = getOne(new QueryWrapper<User>().eq("username", user.getUsername()));
        if (exist != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getRole() == null) {
            user.setRole("worker");
        }
        return save(user);
    }

    public boolean register(User user) {
        return addUser(user);
    }

    public boolean updateUser(User user) {
        if (user.getId() == null) {
            return false;
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        return updateById(user);
    }

    public Page<User> getUserPage(int pageNum, int pageSize, String keyword, String role) {
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("real_name", keyword)
                    .or().like("phone", keyword));
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq("role", role);
        }
        wrapper.orderByDesc("create_time");
        return page(page, wrapper);
    }

    public boolean resetPassword(Long id, String newPassword) {
        if (id == null || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        User user = new User();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }
}
