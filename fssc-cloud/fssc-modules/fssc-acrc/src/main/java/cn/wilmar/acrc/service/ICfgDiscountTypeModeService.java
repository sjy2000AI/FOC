package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgDiscountTypeMode;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author xinpu
 * @description 针对表【cfg_bill_discount_type_mode(票折扣款类型和处理方式配置表)】的数据库操作Service
 * @createDate 2024-11-10 16:01:40
 */
public interface ICfgDiscountTypeModeService extends IService<CfgDiscountTypeMode> {
    /**
     * @Description 获取页面下拉框选项
     * @return java.util.Map<java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>
     * @Author xinpu
     * @Date 2024-11-10 16:25
     */
    Map<String, Object> getPageInitData();

    /**
     * @MethodName: isCfgKeyExisted
     * @Description: 校验配置维度（扣款类型，差异承担方）是否存在
     * @Author: yangmingrui
     * @Date: 2024/11/25 14:06
     * @param: input
     * @param: isImport
     * @return: java.lang.String
     */
    String checkData(List<CfgDiscountTypeMode> input, boolean isImport);

    /**
     * @Description 根据流程编码和扣款类型查询订单原因
     * @param procType 流程编码
     * @param deductionTypeCode 扣款类型编码
     * @return java.util.List<cn.wilmar.acrc.domain.CfgLoanBusinessReason>
     * @Author xinpu
     * @Date 2024-12-24 10:58
     */
    List<CfgLoanBusinessReason> getOrderTypeDataByDeductionType(String procType, String deductionTypeCode);

    /**
     * @MethodName: getOrderTypeDataByBillItem
     * @Description: 根据票折行项目查询订单原因
     * @Author: yangmingrui
     * @Date: 2025/7/25 16:11
     * @param: procType
     * @param: billItem
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgLoanBusinessReason>
     */
    List<CfgLoanBusinessReason> getOrderTypeDataByBillItem(DiffFormBillItem billItem);
}
