package com.mky.scsx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.pojo.ItemType;
import org.apache.ibatis.annotations.Update;

public interface ItemTypeMapper extends BaseMapper<ItemType> {
    Page<ItemType> findItemTypes(Page<ItemType> pageInfo, String param);

    @Update("update item_type set item_type_name = #{itemTypeName} where item_type_id = #{itemTypeId}")
    void updateItemTypeById(Integer itemTypeId, String itemTypeName);
}
