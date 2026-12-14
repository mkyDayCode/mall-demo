package com.mky.scsx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mky.scsx.pojo.ItemType;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface ItemTypeService extends IService<ItemType> {
    ResponseMessage findItemTypeById(Integer itemTypeId);

    ResponseMessage findItemTypes(PageData pageData);

    ResponseMessage addItemType(ItemType itemType);

    ResponseMessage updateItemType(ItemType itemType);

    ResponseMessage deleteItemType(Integer itemTypeId);
}
