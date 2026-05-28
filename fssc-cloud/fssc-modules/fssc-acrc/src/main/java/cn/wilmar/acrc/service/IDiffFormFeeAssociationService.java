package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormFeeAssociation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_fee_association(费用关联关系表)】的数据库操作Service
 * @createDate 2024-12-12 17:28:06
 */
public interface IDiffFormFeeAssociationService extends IService<DiffFormFeeAssociation> {

    /**
     * @MethodName: getAssociationData
     * @Description: 获取关联返还信息
     * @Author: yangmingrui
     * @Date: 2024/12/18 18:37
     * @param: businessId 单据号
     * @param: vkorg 销售组织
     * @param: bu 事业部
     * @param: cust 客户
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormFeeAssociation>
     */
    List<DiffFormFeeAssociation> getAssociationData(String businessId, String vkorg, String bu, String cust);

    /**
     * @MethodName: getFssc3AvailableAssocData
     * @Description:
     * @Author: yangmingrui
     * @Date: 2024/12/20 15:53
     * @param: businessId 单据号
     * @param: vkorg
     * @param: bu
     * @param: cust
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormFeeAssociation>
     */
    List<DiffFormFeeAssociation> getFssc3AvailableAssocData(String businessId, String vkorg, String bu, String cust);

}
