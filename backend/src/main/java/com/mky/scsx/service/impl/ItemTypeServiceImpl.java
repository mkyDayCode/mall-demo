package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mky.scsx.mapper.ItemTypeMapper;
import com.mky.scsx.pojo.ItemType;
import com.mky.scsx.service.ItemTypeService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class ItemTypeServiceImpl extends ServiceImpl<ItemTypeMapper, ItemType> implements ItemTypeService {

    @Resource
    private ItemTypeMapper itemTypeMapper;

    @Override
    public ResponseMessage findItemTypeById(Integer itemTypeId) {
        ItemType itemType = itemTypeMapper.selectById(itemTypeId);
        if (Objects.isNull(itemType)) {
            return new ResponseMessage(500, "该商品类型不存在");
        }

        return new ResponseMessage(200, "查询成功", itemType);
    }

    @Override
    public ResponseMessage findItemTypes(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<ItemType> pageInfo = new Page<>(page, size);
        Page<ItemType> itemTypes = itemTypeMapper.findItemTypes(pageInfo, param);

        return new ResponseMessage(200, "商品类型列表", itemTypes);
    }


    @Override
    public ResponseMessage addItemType(ItemType itemType) {
        String itemTypeName = itemType.getItemTypeName();

        if (StringUtils.isEmpty(itemTypeName)) {
            return new ResponseMessage(500, "商品类别名为空");
        }

        QueryWrapper<ItemType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("item_type_name", itemTypeName);

        if (itemTypeMapper.selectList(queryWrapper).size() > 0) {
            return new ResponseMessage(500, "该商品类型已存在");
        }

        try {
            itemTypeMapper.insert(itemType);
            return new ResponseMessage(200, "添加成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "添加失败");
        }
    }

    @Override
    public ResponseMessage updateItemType(ItemType itemType) {
        Integer itemTypeId = itemType.getItemTypeId();
        String itemTypeName = itemType.getItemTypeName();

        if (StringUtils.isEmpty(itemTypeName)) {
            return new ResponseMessage(500, "商品类别名为空");
        }
        if (itemTypeMapper.selectById(itemTypeId) == null) {
            return new ResponseMessage(500, "该商品类别不存在");
        }

        try {
            itemTypeMapper.updateItemTypeById(itemTypeId, itemTypeName);
            return new ResponseMessage(200, "修改成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "修改失败");
        }
    }

    @Override
    public ResponseMessage deleteItemType(Integer itemTypeId) {
        try {
            itemTypeMapper.deleteById(itemTypeId);
            return new ResponseMessage(200, "删除成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "删除失败");
        }
    }
}
