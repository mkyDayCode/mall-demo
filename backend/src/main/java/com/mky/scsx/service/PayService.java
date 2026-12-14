package com.mky.scsx.service;

import com.mky.scsx.pojo.Pay;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface PayService {




    ResponseMessage addPay(Pay pay);

    ResponseMessage updatePay(Pay pay);

    ResponseMessage deletePay(Integer payId);


    ResponseMessage disablePay(Integer payId);


    ResponseMessage enablePay(Integer payId);

    ResponseMessage invalidList(PageData pageData);

    ResponseMessage findPays(PageData pageData);
}
