package com.mky.scsx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mky.scsx.pojo.User;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface UserService extends IService<User> {

    User findUserByUsername(String username);

    // 登录
    ResponseMessage login(User user);

    // 自助注册：角色固定为普通用户
    ResponseMessage register(User user);

    // 登出：token 来自请求头
    ResponseMessage logout(String token);

    // 定义一个分页查询 + 模糊分页查询的方法
    ResponseMessage findUsers(PageData pageData);

    ResponseMessage addUserAndRole(User user);

    ResponseMessage updateUserAndRole(User user);

    ResponseMessage disabledUser(Integer userId);

    ResponseMessage deleteUser(Integer userId);

    // 黑名单
    ResponseMessage blackList(PageData pageData);

    ResponseMessage userInfo(String username);

    ResponseMessage enableUser(Integer userId);
}
