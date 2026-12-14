package com.mky.scsx.controller;

import com.mky.scsx.pojo.User;
import com.mky.scsx.service.UserService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    @GetMapping("/findUserByUsername/{username}")
    public void findUserByUsername(@PathVariable("username") String username) {
        userService.findUserByUsername(username);
    }

    @PostMapping("/login")
    public ResponseMessage login(@RequestBody User user) {
        return userService.login(user);
    }

    // 普通用户自助注册（角色由服务端固定为普通用户）
    @PostMapping("/register")
    public ResponseMessage register(@RequestBody User user) {
        return userService.register(user);
    }

    @GetMapping("/logout")
    public ResponseMessage logout(@RequestHeader(value = "authorization", required = false) String token) {
        return userService.logout(token);
    }

    @GetMapping("/findUsers")
    public ResponseMessage findUsers(PageData pageData) {
        return userService.findUsers(pageData);
    }

    // 新增用户和角色
    @PostMapping("/addUserAndRole")
    public ResponseMessage addUserAndRole(@RequestBody User user) {
        return userService.addUserAndRole(user);
    }

    // 修改用户信息
    @PutMapping("/updateUserAndRole")
    public ResponseMessage updateUserAndRole(@RequestBody User user) {
        return userService.updateUserAndRole(user);
    }

    @DeleteMapping("/disabledUser/{userId}")
    public ResponseMessage disabledUser(@PathVariable("userId") Integer userId) {
        return userService.disabledUser(userId);
    }

    @DeleteMapping("/deleteUser/{userId}")
    public ResponseMessage deleteUser(@PathVariable("userId") Integer userId) {
        return userService.deleteUser(userId);
    }

    @GetMapping("/blackList")
    public ResponseMessage blackList(PageData pageData) {
        return userService.blackList(pageData);
    }

    // 个人信息展示
    @GetMapping("/userInfo/{username}")
    public ResponseMessage userInfo(@PathVariable("username") String username) {
        return userService.userInfo(username);
    }

    // 启用用户
    @GetMapping("/enableUser/{userId}")
    public ResponseMessage enableUser(@PathVariable("userId") Integer userId) {
        return userService.enableUser(userId);
    }
}
