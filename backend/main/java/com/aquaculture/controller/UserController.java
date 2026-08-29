package com.aquaculture.controller;

import com.aquaculture.entity.User;
import com.aquaculture.service.UserService;
import com.aquaculture.utils.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/page")
    public Result<Page<User>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role) {
        return Result.success(userService.getUserPage(pageNum, pageSize, keyword, role));
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody User user) {
        boolean success = userService.addUser(user);
        return success ? Result.success() : Result.error("添加失败");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody User user) {
        boolean success = userService.updateUser(user);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = userService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String newPassword = (String) params.get("newPassword");
        boolean success = userService.resetPassword(id, newPassword);
        return success ? Result.success() : Result.error("重置密码失败");
    }
}
