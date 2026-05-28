package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormReceiveRv;
import cn.wilmar.acrc.domain.rfc.StacReceiveRv;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
* @author guofeng5
* @description 针对表【stac_form_receive_rv(sap推送过来的rv单信息)】的数据库操作Service
* @createDate 2024-02-01 16:47:36
*/
public interface IStacFormReceiveRvService extends IService<StacFormReceiveRv> {

    /**
     * 按银行流水号获取行项目的汇总金额
     * @param: bankrefid
     * @return: 返回汇总金额
     * @author: guofeng5
     * 2024年4月21日09:13:47
     */
    BigDecimal getTotalAmount(String bankrefid);

    /**
     * 验证必填字段
     * @param: rvInfo
     * @return:
     */
    boolean checkValid(StacReceiveRv rvInfo);



    /**
     * 1、按银行流水号更新已发起流程的流程号，
     * 2、将接收到的RV单信息迁移到备份表
     * @param: bankrefid
     * @param: businessId
     * @return:
     */
    void receiveRvBack(String bankrefid, String businessId);

}
