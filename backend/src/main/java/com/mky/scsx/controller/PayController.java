package com.mky.scsx.controller;

import com.mky.scsx.pojo.Pay;
import com.mky.scsx.service.PayService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController//标注当前类为控制器且返回json数据给前端
@RequestMapping("/pay")//访问类中的每一方法都要加上这个路径
public class PayController {
    //自动装配PayService对象
    //查找
    @Autowired
    private PayService payService;
    @GetMapping("/findPays")
    public ResponseMessage findPays(PageData pageData){
        return payService.findPays(pageData);
    }
    //增加支付信息
    @PostMapping("/addPay")
    public ResponseMessage addPay(@RequestBody Pay pay){
        return payService.addPay(pay);
    }
    //改变支付信息
    @PutMapping("/updatePay")
    @Transactional
    public ResponseMessage updatePay(@RequestBody Pay pay){
        return payService.updatePay(pay);
    }
    //删除支付信息
    @DeleteMapping("/deletePay/{payId}")
    @Transactional
    public ResponseMessage deletePay(@PathVariable Integer payId)
    {
        return payService.deletePay(payId);
    }
    //逻辑删除支付信息
    @DeleteMapping("/disablePay/{payId}")
    public ResponseMessage disablePay(@PathVariable Integer payId)
    {
        return payService.disablePay(payId);
    }
    //获取无效的支付信息
    @GetMapping("/invalidList")
    public ResponseMessage invalidList(PageData pageData){
        return payService.invalidList(pageData);
    }
    //恢复支付信息
    @GetMapping("/enablePay/{payId}")
    public ResponseMessage enablePay(@PathVariable Integer payId)
    {
        return payService.enablePay(payId);
    }
}
