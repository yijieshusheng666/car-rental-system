package org.hnit.cardemo.controller;

import java.util.HashMap;
import java.util.Map;

import org.hnit.cardemo.common.Result;
import org.hnit.cardemo.entity.User;
import org.hnit.cardemo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*", allowCredentials = "false")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String, String> params) {
        String account = params.get("account");
        if (account == null) account = params.get("username");
        if (account == null) account = params.get("phone");
        String password = params.get("password");

        User user = userMapper.selectByAccount(account);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!user.getPassword().equals(password)) {
            return Result.error("密码错误");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/password")
    public Result<String> updatePassword(@RequestParam Long id, @RequestParam String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(newPassword);
        userMapper.updatePassword(id, newPassword);
        return Result.success("密码修改成功");
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestParam Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }
}
