package com.mky.scsx.pojo;

import com.baomidou.mybatisplus.annotation.*;
import com.sun.tracing.dtrace.ArgsAttributes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "user")
public class User {
    @TableId(value = "user_id", type = IdType.AUTO)
    private Integer userId;
    @TableField(value = "user_image")
    private String userImage;
    private String username;
    private String password;
    private Integer userAge;
    private String userGender;
    private String userEmail;
    private String userPhone;
    @TableLogic
    private Integer userState;
    @TableField(exist = false) // 指明修饰的属性不属于表的列名（字段）
    private Role role;
}
