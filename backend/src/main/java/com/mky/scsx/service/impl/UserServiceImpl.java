package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mky.scsx.mapper.UserMapper;
import com.mky.scsx.pojo.User;
import com.mky.scsx.service.UserService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import com.mky.scsx.utils.UserOptions;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Resource
    private UserMapper userMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private PasswordEncoder passwordEncoder;

    public User findUserByUsername(String username) {
        return userMapper.findUserByUsername(username);
    }

    @Override
    public ResponseMessage login(User user) {
        if (Objects.isNull(user)) {
            return new ResponseMessage(500, "请输入账号为密码");
        }
        String username = user.getUsername();
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请输入账号");
        }

        String password = user.getPassword();
        if (StringUtils.isEmpty(password)) {
            return new ResponseMessage(500, "请输入密码");
        }

        User findUser = userMapper.findUserByUsername(username);
        if (Objects.isNull(findUser)) {
            return new ResponseMessage(500, "账号不存在");
        }
        String findPassword = findUser.getPassword();
        // 数据库存的是 BCrypt 密文，用 matches 校验，避免明文比对
        if (!passwordEncoder.matches(password, findPassword)) {
            return new ResponseMessage(500, "密码错误");
        }
        // 登录成功：生成 token，把用户信息写入 Redis，前端后续请求携带该 token
        String token = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set("login:token:" + token, findUser, 30, TimeUnit.MINUTES);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", findUser.getUsername());
        data.put("userImage", findUser.getUserImage());
        data.put("roleId", Objects.isNull(findUser.getRole()) ? null : findUser.getRole().getRoleId());
        return new ResponseMessage(200, "登录成功", data);
    }

    @Override
    public ResponseMessage logout(String token) {
        if (StringUtils.isEmpty(token)) {
            return new ResponseMessage(500, "请先登录");
        }

        redisTemplate.delete("login:token:" + token);
        return new ResponseMessage(200, "退出成功");
    }

    @Override
    @Transactional
    public ResponseMessage register(User user) {
        if (Objects.isNull(user)) {
            return new ResponseMessage(500, "请输入账号和密码");
        }
        String username = user.getUsername();
        String password = user.getPassword();
        String userEmail = user.getUserEmail();
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请输入账号");
        }
        if (StringUtils.isEmpty(password)) {
            return new ResponseMessage(500, "请输入密码");
        }
        if (StringUtils.isEmpty(userEmail)) {
            return new ResponseMessage(500, "请输入邮箱");
        }

        // 账号和邮箱都不能重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .or()
                .eq("user_email", userEmail);
        if (userMapper.selectList(queryWrapper).size() > 0) {
            return new ResponseMessage(500, "账号或邮箱已存在");
        }

        // 自助注册只允许成为普通用户，忽略前端传来的任何角色和状态
        user.setRole(null);
        user.setUserState(0);
        user.setUserImage(null);
        // 密码 BCrypt 加密后再入库，绝不存明文
        user.setPassword(passwordEncoder.encode(password));
        try {
            userMapper.insert(user);
            userMapper.insertUserAndRole(user.getUserId(), 2);
            return new ResponseMessage(200, "注册成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "注册失败");
        }
    }

    @Override
    public ResponseMessage findUsers(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<User> pageInfo = new Page<>(page, size);
        Page<User> users = userMapper.findUsers(pageInfo, param);

        return new ResponseMessage(200, "用户列表", users);
    }

    @Override
    @Transactional
    public ResponseMessage addUserAndRole(User user) {
        String username = user.getUsername();
        String password = user.getPassword();
        String userEmail = user.getUserEmail();
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请输入账号");
        }
        if (StringUtils.isEmpty(password)) {
            return new ResponseMessage(500, "请输入密码");
        }
        if (StringUtils.isEmpty(userEmail)) {
            return new ResponseMessage(500, "请输入邮箱");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .or()
                .eq("user_email", userEmail);

        List<User> users = userMapper.selectList(queryWrapper);
        if (users.size() > 0) {
            return new ResponseMessage(500, "账号或邮箱已存在");
        }

        // 没有这个账号或邮箱的情况，现新增user表，再新增role表
        // 密码 BCrypt 加密后再入库，绝不存明文
        user.setPassword(passwordEncoder.encode(password));
        try {
            userMapper.insert(user);
            Integer userId = user.getUserId();
            Integer roleId = user.getRole().getRoleId();
            userMapper.insertUserAndRole(userId, roleId);
            return new ResponseMessage(200, "新增用户成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "新增用户失败");
        }

    }

    @Override
    @Transactional
    public ResponseMessage updateUserAndRole(User user) {
        String password = user.getPassword();
        String userEmail = user.getUserEmail();
        String userPhone = user.getUserPhone();
        Integer roleId = user.getRole().getRoleId();
        Integer userId = user.getUserId();

        if (StringUtils.isEmpty(password)) {
            return new ResponseMessage(500, "请输入密码");
        }
        if (StringUtils.isEmpty(userEmail)) {
            return new ResponseMessage(500, "请输入邮箱");
        }
        if (StringUtils.isEmpty(userPhone)) {
            return new ResponseMessage(500, "请输入手机号");
        }

        // 密码 BCrypt 加密后再入库，绝不存明文；后续两处更新都复用加密后的值
        password = passwordEncoder.encode(password);

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        User findUser = userMapper.selectOne(queryWrapper.eq("user_email", userEmail));

        if (Objects.nonNull(findUser)) {
            Integer findUserId = findUser.getUserId();
            if (userId.equals(findUserId)) {
//                User updateUser = new User();
//                updateUser.setUserId(userId);
//                updateUser.setPassword(password);
//                updateUser.setUserEmail(userEmail);
//                updateUser.setUserPhone(userPhone);
                User updateUser = UserOptions.updateUser(userId, password, userEmail, userPhone);
                userMapper.updateById(updateUser);
                userMapper.updateUserRoleRel(userId, roleId);
                return new ResponseMessage(200, "更新用户成功");
            } else {
                return new ResponseMessage(500, "邮箱已存在");
            }
        }

//        User updateUser = new User();
//        updateUser.setUserId(userId);
//        updateUser.setPassword(password);
//        updateUser.setUserEmail(userEmail);
//        updateUser.setUserPhone(userPhone);
        User updateUser = UserOptions.updateUser(userId, password, userEmail, userPhone);
        userMapper.updateById(updateUser);
        userMapper.updateUserRoleRel(userId, roleId);

        return new ResponseMessage(200, "更新用户成功");
    }

    @Override
    public ResponseMessage disabledUser(Integer userId) {
        try {
            userMapper.deleteById(userId);
            return new ResponseMessage(200, "删除成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "删除失败");
        }
    }

    @Override
    @Transactional
    public ResponseMessage deleteUser(Integer userId) {
        try {
            // 先删除user表数据
            userMapper.deleteUser(userId);
            //再删除user_role_rel数据
            userMapper.deleteUserRoleRel(userId);
            return new ResponseMessage(200, "删除成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "删除失败");
        }
    }

    // 黑名单
    @Override
    public ResponseMessage blackList(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<User> pageInfo = new Page<>(page, size);
        Page<User> users = userMapper.blackList(pageInfo, param);

        return new ResponseMessage(200, "黑名单", users);
    }

    @Override
    public ResponseMessage userInfo(String username) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        User user = userMapper.findUserByUsername(username);
        if (Objects.isNull(user)) {
            return new ResponseMessage(500, "用户不存在");
        }
        return new ResponseMessage(200, "个人信息", user);
    }

    @Override
    public ResponseMessage enableUser(Integer userId) {
        try {
            userMapper.enableUser(userId);
            return new ResponseMessage(200, "启用成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "启用失败");
        }
    }
}
