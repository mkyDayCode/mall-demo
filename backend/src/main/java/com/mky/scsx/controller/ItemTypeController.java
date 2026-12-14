package com.mky.scsx.controller;

import com.mky.scsx.pojo.ItemType;
import com.mky.scsx.service.ItemTypeService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/itemType")
public class ItemTypeController {

    @Resource
    private ItemTypeService itemTypeService;

    @RequestMapping("/findItemTypeById/{itemTypeId}")
    public ResponseMessage findItemTypeById(@PathVariable("itemTypeId") Integer itemTypeId) {
        return itemTypeService.findItemTypeById(itemTypeId);
    }

    @GetMapping("/findItemTypes")
    public ResponseMessage findItemTypes(PageData pageData) {
        return itemTypeService.findItemTypes(pageData);
    }

    @PostMapping("/addItemType")
    public ResponseMessage addItemType(@RequestBody ItemType itemType) {
        return itemTypeService.addItemType(itemType);
    }

    @PutMapping("/updateItemType")
    public ResponseMessage updateItemType(@RequestBody ItemType itemType) {
        return itemTypeService.updateItemType(itemType);
    }

    @DeleteMapping("/deleteItemType/{itemTypeId}")
    public ResponseMessage deleteItemType(@PathVariable("itemTypeId") Integer itemTypeId) {
        return itemTypeService.deleteItemType(itemTypeId);
    }
}
