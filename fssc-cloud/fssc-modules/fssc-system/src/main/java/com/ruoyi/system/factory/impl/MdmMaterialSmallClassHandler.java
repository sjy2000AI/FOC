package com.ruoyi.system.factory.impl;

import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.MdmMaterialSmallClass;
import com.ruoyi.system.constant.MdmAttributeConstants;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.service.IMdmMaterialSmallClassService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户小类
 * @date 2024/5/11 14:13
 */
public class MdmMaterialSmallClassHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmMaterialSmallClass> smallClassList = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(
                evaRelations ->
                        evaRelations.forEach(
                                evaRelation -> {
                                    MdmMaterialSmallClass smallClass = new MdmMaterialSmallClass();
                                    smallClass.setDeleteFlag(SapConstant.DELETE_X.equalsIgnoreCase(evaRelation.getDelete()) ? CommonConstants.DELETED : CommonConstants.NORMAL);
                                    Optional.ofNullable(evaRelation.getRelationships())
                                            .ifPresent(
                                                    relationships ->
                                                            relationships.forEach(
                                                                    relationship -> {
                                                                        switch (relationship.getKey1()) {
                                                                            case MdmAttributeConstants.MAT_SMALL_CLASS_CODE_ATTR:
                                                                                smallClass.setSmallClass(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_SMALL_CLASS_DESC_ATTR:
                                                                                smallClass.setSmallClassTxt(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_MID_CLASS_CODE_ATTR:
                                                                                smallClass.setMidClass(relationship.getValue1());
                                                                                break;
                                                                            case MdmAttributeConstants.MAT_BIG_CLASS_CODE_ATTR:
                                                                                smallClass.setBigClass(relationship.getValue1());
                                                                                break;
                                                                            default:
                                                                                break;
                                                                        }
                                                                    }
                                                            )

                                            );
                                    smallClassList.add(smallClass);
                                }
                        )
        );
        if (!smallClassList.isEmpty()) {
            IMdmMaterialSmallClassService mdmMaterialSmallClassService = SpringUtils.getBean(IMdmMaterialSmallClassService.class);
            mdmMaterialSmallClassService.saveOrUpdate(smallClassList);
        }
        return true;
    }
}
