package com.mky.scsx.utils;

import com.mky.scsx.mapper.UserMapper;
import com.mky.scsx.pojo.User;

import javax.annotation.Resource;

public class UserOptions {

    static public User updateUser(
            Integer userId,
            String password,
            String userEmail,
            String userPhone) {
        User user = new User();
        user.setUserId(userId);
        user.setPassword(password);
        user.setUserEmail(userEmail);
        user.setUserPhone(userPhone);

        return user;
    }
}
