package cn.wilmar.mdm.factory.impl;

import cn.wilmar.mdm.constant.MdmAttributeConstants;
import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.domain.MdmSapBuslineProdgrp;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;
import cn.wilmar.mdm.service.IMdmSapBuslineProdgrpService;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.SpringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MDG产品组和业务线关联关系
 * @date 2024/5/10 11:30
 */
public class MdmBusinessLineProductGroupRelationHandler implements BasicAndRelationOperator {

    @Override
    public boolean saveData(List<EvaRelations> list) {
        List<MdmSapBuslineProdgrp> sapBuslineProdgrpList = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(item ->
                item.forEach(r -> {
                            MdmSapBuslineProdgrp mdmSapBuslineProdgrp = new MdmSapBuslineProdgrp();
                            mdmSapBuslineProdgrp.setDeleteFlag(SapConstant.DELETE_X.equalsIgnoreCase(r.getDelete()) ? CommonConstants.DELETED : CommonConstants.NORMAL);
                            Optional.ofNullable(r.getRelationships()).ifPresent(
                                    rs ->
                                            rs.forEach(keyPair -> {
                                                //根据keyPair.getKey1()的值写switch-case
                                                switch (keyPair.getKey1()) {
                                                    case MdmAttributeConstants.SPART:
                                                        mdmSapBuslineProdgrp.setProductGroup(keyPair.getValue1());
                                                        break;
                                                    case MdmAttributeConstants.ZYWX:
                                                        mdmSapBuslineProdgrp.setBusinessLine(keyPair.getValue1());
                                                        break;
                                                    default:
                                                        break;
                                                }
                                            })
                            );
                            sapBuslineProdgrpList.add(mdmSapBuslineProdgrp);
                        }
                )
        );
        if (!sapBuslineProdgrpList.isEmpty()) {
            IMdmSapBuslineProdgrpService mdmSapBuslineProdgrpService = SpringUtils.getBean(IMdmSapBuslineProdgrpService.class);
            mdmSapBuslineProdgrpService.saveOrUpdate(sapBuslineProdgrpList);
        }
        return true;
    }
}
