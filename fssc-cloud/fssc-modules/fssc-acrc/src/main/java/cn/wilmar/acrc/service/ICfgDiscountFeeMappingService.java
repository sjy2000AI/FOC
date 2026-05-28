package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgDiscountFeeMapping;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【cfg_discount_fee_mapping(费用映射表)】的数据库操作Service
* @createDate 2025-08-14 14:46:08
*/
public interface ICfgDiscountFeeMappingService extends IService<CfgDiscountFeeMapping> {

    /**
     * @MethodName: queryFeeMapping
     * @Description: 查询费用映射表
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:07
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgDiscountFeeMapping>
     *
     */
    List<CfgDiscountFeeMapping> queryFeeMapping(CfgDiscountFeeMapping filter);

    /**
     * @MethodName: checkData
     * @Description: 校验数据
     * @Author: yangmingrui
     * @Date: 2025/8/14 15:18
     * @param: list
     * @return: java.lang.String
     *
     */
    String checkData(List<CfgDiscountFeeMapping> list);


    /**
     * @MethodName: queryBillFeeMapping
     * @Description:
     * @Author: yangmingrui
     * @Date: 2025/10/13 16:05
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgDiscountFeeMapping>
     *
     */
    List<CfgDiscountFeeMapping> queryBillFeeMapping(CfgDiscountFeeMapping filter);

}
