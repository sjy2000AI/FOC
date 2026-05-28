package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.factory.DeleteAcrcDraftOperator;
import cn.wilmar.acrc.service.IAcrcBatchFormService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: DeleteDraftQquanDiffHandler
 * @Description: 量差流程删除草稿处理类
 * @Author: yangmingrui
 * @CreateAt: 2024-05-16 21:22
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-05-16 21:22
 * @Comments: 量差流程删除草稿
 * @version: V1.0
 */
@Slf4j
public class DeleteDraftQquanDiffHandler implements DeleteAcrcDraftOperator {
    @Override
    public boolean deleteAcrcDraft(List<String> busIdList) {
        if(CollUtil.isEmpty(busIdList)){
            return true;
        }
        try {
            IAcrcBatchFormService batchFormService = SpringUtils.getBean(IAcrcBatchFormService.class);
            batchFormService.deleteQuanDiffDraftById(busIdList);
            return true;
        } catch (ServiceException e) {
            log.error("量差流程删除草稿异常："+e);
            return false;
        }
    }
}
