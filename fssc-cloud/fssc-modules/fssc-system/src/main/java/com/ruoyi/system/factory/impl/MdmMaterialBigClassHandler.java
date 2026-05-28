package com.ruoyi.system.factory.impl;

import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmMaterialBigClass;
import com.ruoyi.system.constant.MdmAttributeConstants;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmMaterialBigClassService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 物料大类主数据
 * @date 2024/5/11 14:09
 */
public class MdmMaterialBigClassHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmMaterialBigClass> bigClassList = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(
                evaRelations ->
                        evaRelations.forEach(
                                evaRelation -> {
                                    MdmMaterialBigClass bigClass = new MdmMaterialBigClass();
                                    bigClass.setDeleteFlag(SapConstant.DELETE_X.equalsIgnoreCase(evaRelation.getDelete()) ? CommonConstants.DELETED : CommonConstants.NORMAL);
                                    Optional.ofNullable(evaRelation.getRelationships())
                                            .ifPresent(
                                                    relationships ->
                                                            relationships.forEach(relationship -> {
                                                                switch (relationship.getKey1()) {
                                                                    case MdmAttributeConstants.MAT_BIG_CLASS_DESC_ATTR:
                                                                        bigClass.setBigClassTxt(relationship.getValue1());
                                                                        break;
                                                                    case MdmAttributeConstants.MAT_BIG_CLASS_CODE_ATTR:
                                                                        bigClass.setBigClass(relationship.getValue1());
                                                                        break;
                                                                    default:
                                                                        break;
                                                                }
                                                            })
                                            );
                                    bigClassList.add(bigClass);
                                }
                        )
        );
        if (!bigClassList.isEmpty()) {
            IMdmMaterialBigClassService mdmMaterialBigClassService = SpringUtils.getBean(IMdmMaterialBigClassService.class);
            mdmMaterialBigClassService.saveOrUpdate(bigClassList);
        }
        return true;
    }
}
