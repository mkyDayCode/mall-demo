package com.mky.scsx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.pojo.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UserMapper extends BaseMapper<User> {
    User findUserByUsername(String username);

    // 定义一个分页查询 + 模糊分页查询的方法

    Page<User> findUsers(@Param("page") Page<User> page, @Param("param") String param); // 返回多条数据

    @Insert("insert into user_role_rel values (#{userId}, #{roleId})")
    void insertUserAndRole(@Param("userId") Integer userId, @Param("roleId") Integer roleId);

    @Update("update user_role_rel set role_id = #{roleId} where user_id = #{userId}")
    void updateUserRoleRel(@Param("userId") Integer userId, @Param("roleId") Integer roleId);

    @Delete("delete from user_role_rel where user_id = #{userId}")
    void deleteUserRoleRel(Integer userId);

    @Delete("delete from user where user_id = #{userId}")
    void deleteUser(Integer userId);


    Page<User> blackList(@Param("page") Page<User> page, @Param("param") String param);

    // 启用用户
    @Update("update user set user_state = 0 where user_id = #{userId}")
    void enableUser(Integer userId);
}
