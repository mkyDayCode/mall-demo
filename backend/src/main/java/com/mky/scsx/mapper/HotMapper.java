package com.mky.scsx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.pojo.Hot;
import org.apache.ibatis.annotations.Param;

public interface HotMapper extends BaseMapper<Hot> {
    Page<Hot> findHots(@Param("page") Page<Hot> pageInfo, @Param("param") String param);
}
