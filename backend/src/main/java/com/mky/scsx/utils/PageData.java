package com.mky.scsx.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 分页查询的工具类
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageData {
    // 当前页
    private Integer page;
    // 每一页显示的数据条数
    private Integer size;
    // 查询参数
    private String param;
}
