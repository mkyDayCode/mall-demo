package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.mapper.PayMapper;
import com.mky.scsx.pojo.Pay;
import com.mky.scsx.service.PayService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
public class PayServiceImpl implements PayService {
    @Resource
    private PayMapper payMapper;
    @Override
    public ResponseMessage findPays(PageData pageData) {
        //取出参数
        Integer page=pageData.getPage();
        Integer size=pageData.getSize();
        String param=pageData.getParam();
        Page<Pay> pageInfo =new Page<>(page,size);
        //验证是否存在
        QueryWrapper<Pay> queryWrapper=new QueryWrapper<>();//创建条件构造器对象
        queryWrapper.like("username", param);
        queryWrapper.or();
        queryWrapper.like("product_name",param);
        IPage<Pay> pays=payMapper.selectPage(pageInfo, queryWrapper);
        return new ResponseMessage(200,"支付信息列表",pays);
    }
    @Override
    public ResponseMessage addPay(Pay pay) {
        //获取支付的信息
        Double outTradeNo=pay.getOutTradeNo();
        Double tradeNo=pay.getTradeNo();
        String productName=pay.getProductName();
        Double totalAmount=pay.getTotalAmount();
        String username=pay.getUsername();
        //验证是否为空
        if(StringUtils.isEmpty(outTradeNo))
        {
            return new ResponseMessage(500,"请输入商户订单号");
        }
        if(StringUtils.isEmpty(tradeNo))
        {
            return new ResponseMessage(500,"请输入支付宝交易号");
        }
        if(StringUtils.isEmpty(productName))
        {
            return new ResponseMessage(500,"请输入商品名称");
        }
        if(StringUtils.isEmpty(totalAmount))
        {
            return new ResponseMessage(500,"请输入商品总价格");
        }
        if(StringUtils.isEmpty(username))
        {
            return new ResponseMessage(500,"请输入购买人");
        }
        //验证是否存在想用的商户订单号
        QueryWrapper<Pay> queryWrapper1=new QueryWrapper<>();//创建条件构造器对象
        queryWrapper1.eq("out_trade_no",outTradeNo);
        //一条数据使用selectOne方法
        List<Pay> pays1=payMapper.selectList(queryWrapper1);//执行查询语句，没有条件的话，参数为null
        //判断账号和邮箱是否能查询到数据
        if(pays1.size()>0)
        {
            return new ResponseMessage(500,"商户订单号已存在");
        }
        //验证是否存在想用的支付宝交易号
        QueryWrapper<Pay> queryWrapper2=new QueryWrapper<>();//创建条件构造器对象
        queryWrapper2.eq("trade_no",tradeNo);
        List<Pay> pays2=payMapper.selectList(queryWrapper2);//执行查询语句，没有条件的话，参数为null
        //判断账号和邮箱是否能查询到数据
        if(pays2.size()>0)
        {
            return new ResponseMessage(500,"支付宝交易号已存在");
        }
        //新增订单，并设置订单为当前时间
        try{
            LocalDateTime nowTime = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDateTime = nowTime.format(formatter).replace("T", " ");
            pay.setCreateTime(formattedDateTime);
            payMapper.insert(pay);
            return new ResponseMessage(200,"新增成功",pay);
        }catch (Exception e){
            System.out.println("发生错误"+e);
            return new ResponseMessage(500,"新增失败");
        }
    }

    @Override
    @Transactional
    public ResponseMessage updatePay(Pay pay){
        //取出支付数据
        Integer payId=pay.getPayId();
        Double tradeNo=pay.getTradeNo();
        //验证是否需要修改支付宝交易号
        Pay findPay=payMapper.selectOne(new QueryWrapper<Pay>().eq("trade_no",tradeNo));
        if(Objects.nonNull(findPay)){
            Integer findPayId=findPay.getPayId();
            if (!(payId.equals(findPayId))) { // 判断修改的 userId 和查询出来的 userId 是否相同
                return new ResponseMessage(500, "支付宝交易号已存在");
            }

        }
        payMapper.updateById(pay);
        //修改关联表
        return new ResponseMessage(200,"修改成功");
    }
    //删除订单信息
    @Override
    @Transactional
    public ResponseMessage deletePay(Integer payId) {
        try {
            payMapper.deletePay(payId);
            return new ResponseMessage(200,"删除成功");
        }catch(Exception e){
            System.out.println("发生错误"+e);
            return new ResponseMessage(500,"删除失败");
        }
    }
    //逻辑删除
    @Override
    public ResponseMessage disablePay(Integer payId) {
        try {
            payMapper.deleteById(payId);
            return new ResponseMessage(200,"禁用成功");
        }catch(Exception e){
            System.out.println("发生错误"+e);
            return new ResponseMessage(500,"禁用失败");
        }
    }
    @Override
    public ResponseMessage invalidList(PageData pageData){
        //取出参数
        Integer page=pageData.getPage();
        Integer size=pageData.getSize();
        String param=pageData.getParam();
        Page<Pay> pageInfo =new Page<>(page,size);
        //验证是否存在
        Page<Pay> pays=payMapper.invalidList(pageInfo, param);
        return new ResponseMessage(200,"无效支付信息列表",pays);
    }
    @Override
    public ResponseMessage enablePay(Integer payId) {
        try{
            payMapper.enablePay(payId);
            return new ResponseMessage(200,"启用成功");
        }catch(Exception e){
            System.out.println("发生错误"+e);
            return new ResponseMessage(500,"启用失败");
        }
    }
}
