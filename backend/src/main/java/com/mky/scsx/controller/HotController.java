package com.mky.scsx.controller;

import com.mky.scsx.pojo.Hot;
import com.mky.scsx.service.HotService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/hot")
public class HotController {
    @Resource
    private HotService hotService;

    @GetMapping("/findHotByHotId/{hotId}")
    public ResponseMessage findHotByHotId(@PathVariable("hotId") Integer hotId)
    {
        return hotService.findHotByHotId(hotId);
    }

    @PostMapping("/addHot")
    public ResponseMessage addHot(@RequestBody Hot hot)
    {
        return hotService.addHot(hot);
    }

    @PutMapping("/updateHot")
    public ResponseMessage updateHot(@RequestBody Hot hot)
    {
        return hotService.updateHot(hot);
    }

    @DeleteMapping("/deleteHot/{hotId}")
    public ResponseMessage deleteHot(@PathVariable("hotId") Integer hotId)
    {
        return hotService.deleteHot(hotId);
    }

    @GetMapping("/findHotList")
    public ResponseMessage findHotList(PageData pageData)
    {
        return hotService.findHotList(pageData);
    }
}
