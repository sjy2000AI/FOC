package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.factory.DeleteAcrcDraftOperator;
import cn.wilmar.acrc.service.IPaymentCollectionService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: DeleteDraftPaymentCollectionHandler
 * @Description: 回款明细获取流程删除草稿处理类
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 10:31
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 10:31
 * @Comments: 回款明细获取流程删除草稿处理类
 * @version: V1.0
 */
@Slf4j
public class DeleteDraftPaymentCollectionHandler implements DeleteAcrcDraftOperator {
    @Override
    public boolean deleteAcrcDraft(List<String> busIdList) {
        if(CollUtil.isEmpty(busIdList)){
            return true;
        }
        try {
            IPaymentCollectionService paymentCollectionService = SpringUtils.getBean(IPaymentCollectionService.class);
            return paymentCollectionService.deleteDraft(busIdList);
        } catch (ServiceException e) {
            log.error("回款明细获取流程删除草稿异常："+e);
            return false;
        }
    }
}
