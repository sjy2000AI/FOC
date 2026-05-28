package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.TallyConstant;
import cn.wilmar.acrc.domain.DiffFormTally;
import cn.wilmar.acrc.service.IAcrcBatchFormUtilService;
import cn.wilmar.acrc.service.IAcrcFormItemProcessService;
import cn.wilmar.acrc.service.IDiffFormTallyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcBatchFormUtilServiceImpl
 * @Description: 对账平台批次表单工具服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-05-09 10:03
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-05-09 10:03
 * @Comments: 对账平台批次表单工具服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcBatchFormUtilServiceImpl implements IAcrcBatchFormUtilService {

    @Autowired
    IDiffFormTallyService tallyService;
    @Autowired
    IAcrcFormItemProcessService acrcFormItemProcessService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void joinSpecUntallyProc(String businessId, List<DiffFormTally> itemList, List<AcrcFormItemProcess> itemProcList) {
        if(CollUtil.isNotEmpty(itemList) && CollUtil.isNotEmpty(itemProcList)){
            itemList.forEach(diffFormTally -> {
                diffFormTally.setBusinessId(businessId);
                diffFormTally.setTallyStatus(TallyConstant.TALLY_STATUS_NO_ZDF);
                diffFormTally.setBatchFlag(0);
                diffFormTally.setTallyMark(0);
            });
            itemProcList.forEach(acrcFormItemProcess -> {
                acrcFormItemProcess.setBusinessId(businessId);
                acrcFormItemProcess.setProcType(AcrcConstant.PROC_TYPE_MATCH);
                acrcFormItemProcess.setBusinessType(AcrcConstant.BUSINESS_TYPE_UNTALLY);
            });
            tallyService.saveAndUpdateItem(itemList);
            acrcFormItemProcessService.coverItemProcData(itemProcList);
        }
    }
}
