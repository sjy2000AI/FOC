package com.ruoyi.system.factory.impl;

import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import com.ruoyi.system.constant.MdmAttributeConstants;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmMaterialMidClassService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 物料中类
 * @date 2024/5/11 14:11
 */
public class MdmMaterialMidClassHandler implements BasicAndRelationOperator {


    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmMaterialMidClass> midClassList = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(
                evaRelations ->
                        evaRelations.forEach(
                                evaRelation -> {
                                    MdmMaterialMidClass midClass = new MdmMaterialMidClass();
                                    midClass.setDeleteFlag(SapConstant.DELETE_X.equalsIgnoreCase(evaRelation.getDelete()) ? CommonConstants.DELETED : CommonConstants.NORMAL);
                                    Optional.ofNullable(evaRelation.getRelationships())
                                            .ifPresent(
                                                    relationships ->
                                                            relationships.forEach(
                                                                    relationship -> {
                                                                        switch (relationship.getKey1()) {
                                                                            case MdmAttributeConstants.MAT_MID_CLASS_CODE_ATTR:
                                                                                midClass.setMidClass(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_MID_CLASS_DESC_ATTR:
                                                                                midClass.setMidClassTxt(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_BIG_CLASS_CODE_ATTR:
                                                                                midClass.setBigClass(relationship.getValue1());
                                                                                break;
                                                                            default:
                                                                                break;
                                                                        }
                                                                    }
                                                            )

                                            );
                                    midClassList.add(midClass);
                                }
                        )
        );
        if (!midClassList.isEmpty()) {
            IMdmMaterialMidClassService mdmMaterialMidClassService = SpringUtils.getBean(IMdmMaterialMidClassService.class);
            mdmMaterialMidClassService.saveOrUpdate(midClassList);
        }
        return true;
    }
}
