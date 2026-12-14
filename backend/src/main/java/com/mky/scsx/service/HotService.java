package com.mky.scsx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mky.scsx.pojo.Hot;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface HotService extends IService<Hot> {
    ResponseMessage findHotByHotId(Integer hotId);

    ResponseMessage addHot(Hot hot);

    ResponseMessage updateHot(Hot hot);

    ResponseMessage deleteHot(Integer hotId);

    ResponseMessage findHotList(PageData pageData);
}
