package cn.wilmar.mdm.factory.impl;

import cn.wilmar.mdm.constant.MdmAttributeConstants;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.domain.MdmCustomerTypeRelation;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmCustomerTypeRelationService;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户组3与客户大小类关联关系
 * @date 2024/5/9 15:02
 */
public class MdmCustomerTypeHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmCustomerTypeRelation> customerTypes = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(item ->
                item.forEach(r -> {
                            MdmCustomerTypeRelation customerTypeRelation = new MdmCustomerTypeRelation();
                            customerTypeRelation.setDel(SapConstant.DELETE_X.equalsIgnoreCase(r.getDelete()) ? CommonConstants.DELETED : CommonConstants.NORMAL);
                            Optional.ofNullable(r.getRelationships()).ifPresent(
                                    rs ->
                                            rs.forEach(keyPair -> {
                                                //根据keyPair.getKey1()的值写switch-case
                                                switch (keyPair.getKey1()) {
                                                    case MdmAttributeConstants.KVGR3:
                                                        customerTypeRelation.setKvgr3(keyPair.getValue1());
                                                        break;
                                                    case MdmAttributeConstants.ZKHDLDM:
                                                        customerTypeRelation.setZkhdldm(keyPair.getValue1());
                                                        break;
                                                    case MdmAttributeConstants.ZKHXLDM:
                                                        customerTypeRelation.setZkhxldm(keyPair.getValue1());
                                                        break;
                                                    case MdmAttributeConstants.ZYWX:
                                                        customerTypeRelation.setZywx(keyPair.getValue1());
                                                        break;
                                                    default:
                                                        break;
                                                }
                                            })
                            );
                            customerTypes.add(customerTypeRelation);
                        }
                )
        );
        if (!customerTypes.isEmpty()) {
            IMdmCustomerTypeRelationService customerTypeRelationService = SpringUtils.getBean(IMdmCustomerTypeRelationService.class);
            customerTypeRelationService.saveOrUpdate(customerTypes);
        }
        return true;
    }
}
