package com.mky.scsx.mapper;
//操作表的接口对象
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.pojo.Pay;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;


//BaseMapper<T> 由mp提供的dao接口
public interface PayMapper extends BaseMapper<Pay> {
    @Delete("delete from `pay` where pay_id=#{payId}")
    void deletePay(Integer payId);
    @Update("update `pay` set `pay_state`=0 where `pay_id`=#{payId}")
    void enablePay(Integer payId);

    Page<Pay> invalidList(@Param("page") Page<Pay> pageInfo,
                          @Param("param") String param);
}
