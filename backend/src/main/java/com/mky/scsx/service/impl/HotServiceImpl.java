package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mky.scsx.mapper.HotMapper;
import com.mky.scsx.pojo.Hot;
import com.mky.scsx.pojo.Product;
import com.mky.scsx.pojo.User;
import com.mky.scsx.service.HotService;
import com.mky.scsx.utils.HotOptions;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ProductOptions;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class HotServiceImpl extends ServiceImpl<HotMapper, Hot> implements HotService {

    @Resource
    private HotMapper hotMapper;

    @Override
    public ResponseMessage findHotByHotId(Integer hotId) {
        Hot hot = hotMapper.selectById(hotId);
        if (Objects.isNull(hot)) {
            return new ResponseMessage(500, "该热销商品不存在");
        }

        return new ResponseMessage(200, "查询成功", hot);
    }

    @Override
    public ResponseMessage addHot(Hot hot) {
        String hotName = hot.getHotName();

        if (!HotOptions.testHotInputLegal(hot)) {
            return new ResponseMessage(500, "输入不合法");
        }

        QueryWrapper<Hot> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("hot_name", hotName);

        List<Hot> hots = hotMapper.selectList(queryWrapper);
        if (hots.size() > 0) {
            return new ResponseMessage(500, "该热销商品已存在");
        }

        try {
            hotMapper.insert(hot);
            return new ResponseMessage(200, "添加热销商品成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "添加热销商品失败");
        }
    }

    @Override
    public ResponseMessage updateHot(Hot hot) {
        Integer hotId = hot.getHotId();
        String hotName = hot.getHotName();
        double hotPrice = hot.getHotPrice();
        String hotDescription = hot.getHotDescription();

        if (!HotOptions.testHotInputLegal(hot)) {
            return new ResponseMessage(500, "更改的值不合法");
        }
        Hot findHot = hotMapper.selectById(hotId);
        if (Objects.isNull(findHot)) {
            return new ResponseMessage(500, "该热销商品不存在");
        }
        if (hotName.equals(findHot.getHotName()) && hotPrice == findHot.getHotPrice() && hotDescription.equals(findHot.getHotDescription())) {
            return new ResponseMessage(500, "热单信息未改变");
        }

        Hot updateHot = HotOptions.updateHot(findHot.getHotId(), findHot.getHotImageName(), hotName, hotDescription, hotPrice);
        hotMapper.updateById(updateHot);
        return new ResponseMessage(200, "修改成功");

    }

    @Override
    public ResponseMessage deleteHot(Integer hotId) {
        try {
            hotMapper.deleteById(hotId);
            return new ResponseMessage(200, "删除成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "删除失败");
        }

    }

    @Override
    public ResponseMessage findHotList(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<Hot> pageInfo = new Page<>(page, size);
        Page<Hot> hots = hotMapper.findHots(pageInfo, param);

        return new ResponseMessage(200, "热单列表", hots);
    }
}
