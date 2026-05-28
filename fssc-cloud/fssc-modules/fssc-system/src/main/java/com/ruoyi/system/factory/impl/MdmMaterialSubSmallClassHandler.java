package com.ruoyi.system.factory.impl;

import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmMaterialSubSmallClass;
import com.ruoyi.system.constant.MdmAttributeConstants;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmMaterialSubSmallClassService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 物料小小类
 * @date 2024/5/11 14:31
 */
public class MdmMaterialSubSmallClassHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmMaterialSubSmallClass> subSmallClassList = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(
                evaRelations ->
                        evaRelations.forEach(
                                evaRelation -> {
                                    MdmMaterialSubSmallClass subSmallClass = new MdmMaterialSubSmallClass();
                                    subSmallClass.setDeleteFlag(SapConstant.DELETE_X.equalsIgnoreCase(evaRelation.getDelete()) ? CommonConstants.DELETED : CommonConstants.NORMAL);
                                    Optional.ofNullable(evaRelation.getRelationships())
                                            .ifPresent(
                                                    relationships ->
                                                            relationships.forEach(
                                                                    relationship -> {
                                                                        switch (relationship.getKey1()) {
                                                                            case MdmAttributeConstants.MAT_SUB_SMALL_CLASS_CODE_ATTR:
                                                                                subSmallClass.setSubSmallClass(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_SUB_SMALL_CLASS_DESC_ATTR:
                                                                                subSmallClass.setSubSmallClassTxt(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_SMALL_CLASS_CODE_ATTR:
                                                                                subSmallClass.setSmallClass(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_MID_CLASS_CODE_ATTR:
                                                                                subSmallClass.setMidClass(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_BIG_CLASS_CODE_ATTR:
                                                                                subSmallClass.setBigClass(relationship.getValue1());
                                                                                break;
                                                                            default:
                                                                                break;
                                                                        }
                                                                    }
                                                            )
                                            );
                                    subSmallClassList.add(subSmallClass);
                                }
                        )
        );
        if (!subSmallClassList.isEmpty()) {
            IMdmMaterialSubSmallClassService mdmMaterialSubSmallClassService = SpringUtils.getBean(IMdmMaterialSubSmallClassService.class);
            mdmMaterialSubSmallClassService.saveOrUpdate(subSmallClassList);
        }
        return true;
    }
}
