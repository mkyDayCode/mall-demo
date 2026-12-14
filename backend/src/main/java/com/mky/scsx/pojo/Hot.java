package com.mky.scsx.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@TableName("hot")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Hot {
    @TableId(value = "hot_id", type = IdType.AUTO)
    private Integer hotId;
    private String hotName;
    private String hotImageName;
    private String hotDescription;
    private double hotPrice;
}
